begin;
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
notify pgrst, 'reload schema';
commit;
