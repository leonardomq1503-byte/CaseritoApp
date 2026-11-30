-- Caserito | Catálogo ficticio para probar búsqueda, mapa, favoritos y reservas.
-- Ejecuta el archivo completo en el SQL Editor del proyecto de pruebas.
begin;

-- Serializa dos ejecuciones simultáneas de este mismo catálogo.
select pg_advisory_xact_lock(23001, 202611);

-- Una importación con IDs explícitos puede dejar atrasado el contador.
-- Bloqueamos escrituras mientras calculamos el siguiente ID libre.
lock table public.categorias, public.tiendas, public.ubicaciones, public.productos_oferta
  in share row exclusive mode;
do $contadores$
declare
  tabla regclass;
  secuencia regclass;
  mayor bigint;
  ultimo bigint;
  usado boolean;
begin
  foreach tabla in array array['public.categorias'::regclass, 'public.tiendas'::regclass,
      'public.ubicaciones'::regclass, 'public.productos_oferta'::regclass] loop
    secuencia := pg_get_serial_sequence(tabla::text, 'id')::regclass;
    if secuencia is null then raise exception 'No se encontró el contador de %.id', tabla; end if;
    execute format('select max(id) from %s', tabla) into mayor;
    execute format('select last_value, is_called from %s', secuencia) into ultimo, usado;
    if mayor > ultimo or (mayor = ultimo and not usado) then
      execute format('alter sequence %s restart with %s', secuencia, mayor + 1);
    end if;
  end loop;
end;
$contadores$;

do $catalogo$
declare
  -- Opcional: antes de la primera ejecución, sustituye NULL por el UUID
  -- entre comillas de un perfil de prueba de public.usuarios. Esa cuenta
  -- podrá ver estas tiendas en Mi negocio. NULL crea solo el catálogo público.
  propietario_demo uuid := NULL;
  tienda record;
  producto record;
  tienda_id bigint;
  sucursal_id bigint;
  categoria_id bigint;
begin
  if propietario_demo is not null and not exists (
    select 1 from public.usuarios where id = propietario_demo
  ) then
    raise exception 'El UUID de prueba no tiene un perfil en public.usuarios';
  end if;

  for tienda in
    select * from (values
      ('CERCADO', 'Bodega El Sillar (demo)', 'Abarrotes', 'Cercado',
       'Punto de prueba cerca de la Plaza de Armas', -16.3992, -71.5371, 'Lun–sáb 08:00–20:00'),
      ('YANAHUARA', 'Horno de Yanahuara (demo)', 'Panadería', 'Yanahuara',
       'Punto de prueba cerca del mirador de Yanahuara', -16.3817, -71.5402, 'Lun–sáb 07:00–18:00'),
      ('CAYMA', 'Huerta de Cayma (demo)', 'Frutas y verduras', 'Cayma',
       'Punto de prueba cerca de la plaza de Cayma', -16.3631, -71.5447, 'Lun–sáb 07:30–17:00')
    ) as t(clave, nombre, categoria, zona, direccion, lat, lon, horario)
  loop
    select id into categoria_id from public.categorias
      where nombre = tienda.categoria and id_padre is null order by id limit 1;
    if categoria_id is null then
      insert into public.categorias (nombre) values (tienda.categoria) returning id into categoria_id;
    end if;

    -- Marca propia de este lote. No reutiliza comercios por su nombre visible.
    select id into tienda_id from public.tiendas
      where razon_social = 'CASERITO-DEMO-AQP-V1-' || tienda.clave order by id limit 1;
    if tienda_id is null then
      insert into public.tiendas (id_cuenta_responsable, nombre_comercial, razon_social,
        tipo_negocio, categoria_principal, descripcion, estado)
      values (propietario_demo, tienda.nombre, 'CASERITO-DEMO-AQP-V1-' || tienda.clave,
        tienda.categoria, tienda.categoria, 'Comercio ficticio para pruebas de Caserito en Arequipa.', 'verificada')
      returning id into tienda_id;
    end if;

    select id into sucursal_id from public.ubicaciones
      where id_tienda = tienda_id and nombre_sucursal = tienda.zona order by id limit 1;
    if sucursal_id is null then
      insert into public.ubicaciones (id_tienda, nombre_sucursal, direccion, ciudad,
        pais, latitud, longitud, horarios, estado)
      values (tienda_id, tienda.zona, tienda.direccion, 'Arequipa', 'Perú',
        tienda.lat, tienda.lon, tienda.horario, 'activa')
      returning id into sucursal_id;
    end if;

    for producto in
      select * from (values
        ('CERCADO',   'ARR', 'Arroz extra, 1 kg',           5.80,  4.60, 18),
        ('CERCADO',   'ACE', 'Aceite vegetal, 1 L',        9.50,  7.90, 10),
        ('CERCADO',   'AVE', 'Avena en hojuelas, 500 g',   6.00,  4.80,  8),
        ('YANAHUARA', 'PAN', 'Pan de tres puntas, 6 uds.', 4.50,  3.50, 12),
        ('YANAHUARA', 'EMP', 'Empanadas de queso, 2 uds.', 9.00,  7.00,  6),
        ('YANAHUARA', 'QUE', 'Queque de naranja entero',  18.00, 14.00,  1),
        ('CAYMA',     'PAL', 'Palta fuerte, 1 kg',        11.00,  8.50,  9),
        ('CAYMA',     'MAN', 'Mandarina, 1 kg',            5.50,  4.20, 15),
        ('CAYMA',     'TOM', 'Tomate, 1 kg',               4.80,  3.60, 11)
      ) as p(clave, codigo, nombre, regular, oferta, stock)
      where p.clave = tienda.clave
    loop
      insert into public.productos_oferta (id_ubicacion, sku, nombre, descripcion,
        id_categoria, precio_original, precio_oferta, tipo_descuento, stock_disponible,
        fecha_inicio, fecha_fin, estado, condiciones)
      select sucursal_id, 'DEMO-AQP-' || producto.codigo, producto.nombre,
        'Oferta de prueba para recojo en ' || tienda.zona || '.', categoria_id,
        producto.regular, producto.oferta, 'monto', producto.stock,
        now(), now() + interval '30 days', 'activo', 'Recojo en tienda durante el horario de atención.'
      where not exists (select 1 from public.productos_oferta
        where id_ubicacion = sucursal_id and sku = 'DEMO-AQP-' || producto.codigo);
    end loop;
  end loop;
end;
$catalogo$;
commit;

-- En la primera carga debes ver tres filas con tres ofertas cada una.
select t.nombre_comercial, u.nombre_sucursal, u.ciudad, count(p.id) as ofertas_demo
from public.tiendas t
join public.ubicaciones u on u.id_tienda = t.id
join public.productos_oferta p on p.id_ubicacion = u.id
where t.razon_social like 'CASERITO-DEMO-AQP-V1-%' and p.sku like 'DEMO-AQP-%'
group by t.id, t.nombre_comercial, u.id, u.nombre_sucursal, u.ciudad
order by t.nombre_comercial;
