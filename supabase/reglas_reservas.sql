-- Ejecutar una vez en el SQL Editor después de reservas_recibidas.sql.
begin;
create extension if not exists pg_cron;

-- Las reservas anteriores sin plazo tienen hasta dos horas desde la migración.
update public.reservas r
set fecha_expiracion = least(now() + interval '2 hours', p.fecha_fin)
from public.productos_oferta p
where r.id_producto = p.id and r.fecha_expiracion is null
  and r.estado in ('pendiente', 'confirmada');

create index if not exists reservas_por_vencer_idx
on public.reservas(fecha_expiracion, id)
where estado in ('pendiente', 'confirmada');

-- Verifica el reloj después de adquirir la fila, incluso si la petición esperó
-- por otra transacción. La tarea de vencimiento conserva el derecho a liberarla.
create or replace function public.validar_plazo_reserva()
returns trigger language plpgsql set search_path = '' as $$
begin
  if old.estado in ('pendiente','confirmada') and new.estado <> old.estado
     and new.estado <> 'expirada' and old.fecha_expiracion <= clock_timestamp() then
    raise exception 'El plazo de retiro terminó';
  end if;
  return new;
end;
$$;
drop trigger if exists validar_plazo_reserva on public.reservas;
create trigger validar_plazo_reserva before update of estado on public.reservas
for each row execute function public.validar_plazo_reserva();

drop function if exists public.crear_reserva(bigint, bigint, integer);
create function public.crear_reserva(p_id_producto bigint, p_id_ubicacion bigint, p_cantidad integer)
returns table(reserva_id bigint, stock_restante integer, fecha_expiracion timestamptz)
language plpgsql security definer set search_path = '' as $$
declare
  comprador uuid := auth.uid();
  oferta public.productos_oferta%rowtype;
  instante timestamptz;
begin
  if comprador is null or p_cantidad is null or p_cantidad < 1 then
    raise exception 'Inicia sesión e indica una cantidad válida';
  end if;
  select p.* into oferta from public.productos_oferta p
  join public.ubicaciones u on u.id = p.id_ubicacion
  join public.tiendas t on t.id = u.id_tienda
  where p.id = p_id_producto and u.id = p_id_ubicacion
    and u.estado in ('activa','solo_recogida') and t.estado = 'verificada'
  for update of p;
  instante := clock_timestamp();
  if oferta.id is null or oferta.estado <> 'activo' or oferta.fecha_inicio > instante
     or oferta.fecha_fin <= instante or oferta.stock_disponible < p_cantidad then
    raise exception 'La oferta ya no está disponible en la cantidad solicitada';
  end if;
  stock_restante := oferta.stock_disponible - p_cantidad;
  fecha_expiracion := least(instante + interval '2 hours', oferta.fecha_fin);
  update public.productos_oferta set stock_disponible = stock_restante,
    estado = case when stock_restante = 0 then 'agotado' else 'activo' end
  where id = oferta.id;
  insert into public.reservas(id_usuario,id_producto,id_ubicacion,cantidad,estado,fecha_reserva,fecha_expiracion)
  values(comprador,oferta.id,p_id_ubicacion,p_cantidad,'pendiente',instante,fecha_expiracion)
  returning id into reserva_id;
  return next;
end;
$$;
revoke all on function public.crear_reserva(bigint,bigint,integer) from public, anon;
grant execute on function public.crear_reserva(bigint,bigint,integer) to authenticated;

create or replace function public.expirar_reservas_vencidas()
returns integer language plpgsql set search_path = '' as $$
declare
  grupo record;
  total integer := 0;
begin
  for grupo in
    with vencidas as (
      select id from public.reservas
      where estado in ('pendiente','confirmada') and fecha_expiracion <= now()
      order by fecha_expiracion, id limit 500 for update skip locked
    ), liberadas as (
      update public.reservas r set estado = 'expirada' from vencidas v where r.id = v.id
      returning r.id_producto, r.cantidad
    )
    select id_producto, sum(cantidad) as unidades, count(*) as reservas
    from liberadas group by id_producto order by id_producto
  loop
    update public.productos_oferta set stock_disponible = stock_disponible + grupo.unidades,
      estado = case when estado in ('activo','agotado') and fecha_fin <= now() then 'expirado'
                    when estado = 'agotado' and fecha_inicio <= now() then 'activo'
                    else estado end
    where id = grupo.id_producto;
    total := total + grupo.reservas;
  end loop;
  return total;
end;
$$;
revoke all on function public.expirar_reservas_vencidas() from public, anon, authenticated;
select cron.schedule('caserito-expirar-reservas', '* * * * *', 'select public.expirar_reservas_vencidas()');
notify pgrst, 'reload schema';
commit;
