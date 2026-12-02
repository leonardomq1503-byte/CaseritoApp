-- Requiere el alta existente de public.usuarios desde Supabase Auth.
begin;

create or replace function public.crear_negocio_del_perfil()
returns trigger language plpgsql security definer set search_path = '' as $$
declare
  solicitud jsonb;
  tienda_id bigint;
  lat double precision;
  lon double precision;
begin
  select raw_user_meta_data->'solicitud_tienda' into solicitud
  from auth.users where id = new.id
    and raw_user_meta_data->>'tipo_usuario' = 'staff_tienda';
  if solicitud is null then return new; end if;

  if jsonb_typeof(solicitud) <> 'object'
    or nullif(trim(solicitud->>'nombre'), '') is null
    or nullif(trim(solicitud->>'direccion'), '') is null
    or nullif(trim(solicitud->>'ciudad'), '') is null then
    raise exception 'Completa los datos de la sucursal';
  end if;
  lat := (solicitud->>'latitud')::double precision;
  lon := (solicitud->>'longitud')::double precision;
  if (lat is null) <> (lon is null) or lat not between -90 and 90
    or lon not between -180 and 180 then
    raise exception 'La ubicación seleccionada no es válida';
  end if;

  insert into public.tiendas(id_cuenta_responsable, nombre_comercial, estado)
  values(new.id, trim(solicitud->>'nombre'), 'pendiente') returning id into tienda_id;
  insert into public.ubicaciones(id_tienda, nombre_sucursal, direccion, ciudad, pais, latitud, longitud, estado)
  values(tienda_id, 'Principal', trim(solicitud->>'direccion'), trim(solicitud->>'ciudad'),
    'Perú', lat, lon, 'activa');
  return new;
end;
$$;
revoke all on function public.crear_negocio_del_perfil() from public, anon, authenticated;
drop trigger if exists caserito_alta_comercio on public.usuarios;
create trigger caserito_alta_comercio after insert on public.usuarios
for each row execute function public.crear_negocio_del_perfil();

-- La app verifica que el alta esté instalada antes de crear la cuenta comercial.
create or replace function public.alta_comercio_disponible()
returns boolean language sql stable set search_path = '' as $$
  select exists(select 1 from pg_catalog.pg_trigger
    where tgrelid = 'public.usuarios'::regclass and tgname = 'caserito_alta_comercio'
    and tgenabled in ('O','A'));
$$;
revoke all on function public.alta_comercio_disponible() from public;
grant execute on function public.alta_comercio_disponible() to anon, authenticated;
notify pgrst, 'reload schema';
commit;
