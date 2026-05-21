# SmartRest POS v2.0 — Guía de Mejoras

## Requisitos
- Java 11 o superior
- NetBeans IDE (o compilar manualmente con javac)

## Cómo compilar
Abrir el proyecto en NetBeans y presionar F6, o desde terminal:
```
cd SmartRestPOS
javac -d build/classes -sourcepath src src/Controlador/Main.java
java -cp build/classes Controlador.Main
```

## Mejoras Implementadas

### 1. Logo BETA y Estética del Menú Principal
- Logo circular animado con gradiente y letra "S"
- Badge **BETA** naranja junto al título
- Botones con efecto hover y gradiente
- Ícono de ventana generado dinámicamente
- Versión y localización (Pasto, Nariño)

### 2. Ícono en la barra superior
- Imagen circular azul oscuro con "S" blanca generada por código
- Se muestra en la barra de título del sistema operativo

### 3. Botón de Configuración (⚙)
Requiere usuario/contraseña del responsable (default: admin / 1234).
Secciones:
- **👤 Admin**: Cambiar usuario y contraseña del responsable
- **🧑 Meseros**: Agregar / eliminar meseros
- **🍔 Comidas**: Agregar / eliminar / subir imagen PNG comidas
- **🥤 Bebidas**: Agregar / eliminar / subir imagen PNG bebidas
- **💳 Medios de Pago**: Agregar / eliminar formas de pago
- **💰 Precios**: Editar precio de cualquier producto

### 4. Servir en Mesa / Para Llevar
- Selección en la barra superior del Módulo Mesero
- Para Llevar agrega **+$1.000 de desechable y empaque**
- Se muestra en la factura y en el módulo de caja
- Próximamente: Domicilios

### 5. Contador se reinicia al agregar
- Después de agregar un producto al pedido, el spinner de cantidad vuelve a 1 automáticamente

### 6. Maximizar ventana
- Módulo Mesero abre maximizado
- Todas las ventanas son redimensionables

### 7. Búsqueda en Reporte de Ventas
- **Tab Facturas**: busca por mesero, mesa, método de pago, tipo, o nombre de producto
- **Tab Inventario**: filtra por nombre de producto (ej: "Hamburguesa")
- Muestra cantidad vendida e ingresos por producto

### 8. Análisis de Ganancias
- Total ventas del día
- N° de transacciones
- Ticket promedio
- Producto más y menos vendido
- Total cargos por desechables
- Desglose por método de pago con porcentajes
