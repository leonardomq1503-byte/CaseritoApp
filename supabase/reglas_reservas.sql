-- Instalación completa del flujo de reservas en el SQL Editor de Supabase.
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

-- Cancela una reserva pendiente del usuario autenticado y devuelve las unidades
-- al stock dentro de la misma transacción.
create or replace function public.cancelar_reserva(p_id_reserva bigint)
returns table (
  reserva_id bigint,
  reserva_estado text,
  stock_restante integer,
  oferta_estado text
)
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_usuario uuid := auth.uid();
  v_reserva public.reservas%rowtype;
  v_stock integer;
  v_estado_oferta text;
begin
  if v_usuario is null then
    raise exception 'Debes iniciar sesión para cancelar una reserva';
  end if;

  select * into v_reserva
  from public.reservas r
  where r.id = p_id_reserva
  for update;

  if not found then
    raise exception 'No se encontró la reserva';
  end if;
  if v_reserva.id_usuario <> v_usuario then
    raise exception 'No tienes permiso para cancelar esta reserva';
  end if;
  if v_reserva.estado <> 'pendiente' then
    raise exception 'Solo se pueden cancelar reservas pendientes';
  end if;

  update public.reservas r
  set estado = 'cancelada'
  where r.id = v_reserva.id;

  update public.productos_oferta p
  set stock_disponible = p.stock_disponible + v_reserva.cantidad,
      estado = case
        when p.estado = 'agotado' and p.fecha_fin <= now() then 'expirado'
        when p.estado = 'agotado' and p.fecha_inicio <= now() and p.fecha_fin > now() then 'activo'
        else p.estado
      end
  where p.id = v_reserva.id_producto
  returning p.stock_disponible, p.estado into v_stock, v_estado_oferta;

  if not found then
    raise exception 'No se encontró el producto de la reserva';
  end if;

  return query select v_reserva.id, 'cancelada'::text, v_stock, v_estado_oferta;
end;
$$;

revoke execute on function public.cancelar_reserva(bigint) from public, anon;
grant execute on function public.cancelar_reserva(bigint) to authenticated;

create or replace function public.reservas_recibidas()
returns table(id bigint, cliente text, producto text, tienda text, sucursal text,
  cantidad integer, estado text, plazo text, vencida boolean)
language sql stable security definer set search_path = '' as $$
  select r.id, c.nombre, p.nombre, t.nombre_comercial, u.nombre_sucursal,
    r.cantidad, r.estado,
    to_char(r.fecha_expiracion at time zone 'America/Lima','DD/MM/YYYY HH24:MI'),
    coalesce(r.fecha_expiracion <= now(), false)
  from public.reservas r
  join public.usuarios c on c.id = r.id_usuario
  join public.productos_oferta p on p.id = r.id_producto and p.id_ubicacion = r.id_ubicacion
  join public.ubicaciones u on u.id = r.id_ubicacion
  join public.tiendas t on t.id = u.id_tienda
  where t.id_cuenta_responsable = auth.uid() and t.estado = 'verificada'
  order by case r.estado when 'pendiente' then 0 when 'confirmada' then 1 else 2 end,
    r.fecha_reserva desc, r.id desc;
$$;

create or replace function public.atender_reserva(p_id bigint, p_estado text)
returns void language plpgsql security definer set search_path = '' as $$
begin
  update public.reservas r set estado = p_estado
  from public.productos_oferta p, public.ubicaciones u, public.tiendas t
  where r.id = p_id and p.id = r.id_producto and p.id_ubicacion = r.id_ubicacion
    and u.id = r.id_ubicacion and t.id = u.id_tienda
    and t.id_cuenta_responsable = auth.uid() and t.estado = 'verificada'
    and (r.fecha_expiracion is null or r.fecha_expiracion > now())
    and ((r.estado = 'pendiente' and p_estado = 'confirmada')
      or (r.estado = 'confirmada' and p_estado = 'recogida'));
  if not found then raise exception 'La reserva ya no admite esta operación'; end if;
end;
$$;
revoke all on function public.reservas_recibidas(), public.atender_reserva(bigint,text) from public, anon;
grant execute on function public.reservas_recibidas(), public.atender_reserva(bigint,text) to authenticated;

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

-- Resultado de la instalación en el SQL Editor.
select jobname as tarea, schedule as frecuencia, active as activa
from cron.job
where jobname = 'caserito-expirar-reservas' and username = current_user;
