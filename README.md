🛍️ Tienda Indiani - API REST
API REST desarrollada con Java y Spring Boot para una tienda de indumentaria. El sistema permite administrar
productos, realizar búsquedas inteligentes con filtrado de stock y procesar pedidos.

⚙️ Configuración y Ejecución

Clonar el repositorio o descargar el código fuente.

Abrir el proyecto en IntelliJ IDEA.

Esperar a que Maven descargue las dependencias.

Ejecutar la clase principal: TiendaIndianiApplication.

La aplicación iniciará en el puerto 8080.

🗄️ Base de Datos (H2 Console)
El proyecto utiliza una base de datos en memoria. Cada vez que reinicies la aplicación, los datos se limpiarán.

URL de Acceso: http://localhost:8080/h2-console

Driver Class: org.h2.Driver

JDBC URL: jdbc:h2:mem:Tienda_Indiani

User Name: sa

Password: (dejar vacío)

⚡ Script de Carga Inicial (Opcional)
Para no iniciar con la base vacía, puedes ejecutar este SQL en la consola H2:

SQL

INSERT INTO productos (nombre, categoria, descripcion, precio, stock) VALUES
('Remera Lisa Indiani', 'Ropa', 'Algodón 100% color azul', 15000, 10),
('Camisa Cuadros Indiani', 'Ropa', 'Camisa formal oficina', 25000, 5),
('Cinto Cuero Indiani', 'Accesorios', 'Cuero genuino negro', 12000, 20),
('Gorra Visera Indiani', 'Accesorios', 'Gorra ajustable', 8000, 0);

📡 Documentación de la API
La URL base para todos los endpoints es: http://localhost:8080/api/indiani

1. Crear Producto
   Guarda un nuevo producto en la base de datos.

Funcionalidad: Formatea automáticamente el nombre (Primera Letra Mayúscula).

Método: POST

Endpoint: /productos

Body (JSON):

JSON

{
"nombre": "camisa lino blanca",
"categoria": "Ropa",
"descripcion": "Ideal verano",
"precio": 28000,
"stock": 15
}

2. Listar Todos
   Obtiene el listado completo de productos sin filtros.

Método: GET

Endpoint: /productos

3. Buscar Productos (Buscador Inteligente)
   Permite buscar por ID, Nombre parcial o Precio máximo.

Funcionalidad: Devuelve un objeto con un mensaje y dos listas separadas: conStock y sinStock.

Método: GET

Endpoint: /buscar

Parámetros (Query Params):

?nombre=remera (Busca coincidencias parciales)

?precioMax=20000 (Busca precios menores al indicado)

?id=1 (Busca por ID específico)

Ejemplo de Respuesta:

JSON

{
"mensaje": "Búsqueda exitosa",
"conStock": [ ...productos disponibles... ],
"sinStock": [ ...productos agotados... ]
}

4. Actualizar Producto
   Modifica un producto existente.

Funcionalidad: Solo actualiza los campos enviados; si un campo es nulo, mantiene el valor original.

Método: PUT

Endpoint: /productos/{id}

Body (JSON) - Ejemplo edición parcial:

JSON

{
"precio": 32000,
"stock": 10
}

5. Eliminar Producto
   Borra un producto de la base de datos permanentemente.

Método: DELETE

Endpoint: /productos/{id}

6. Procesar Pedido
   Calcula el total a pagar de una lista de productos y verifica stock.

Método: POST

Endpoint: /pedido

Body (JSON):

JSON

[
{ "productoId": 1, "cantidad": 2 },
{ "productoId": 3, "cantidad": 1 }
]
Respuesta: Devuelve el total monetario, cantidad de prendas y detalle de la operación.

📂 Estructura del Proyecto
El código está organizado bajo el paquete com.indiani.tiendaindiani:

model: Contiene las entidades (Producto) y objetos de transferencia (ItemPedido, RespuestaBusqueda).

repository: Interfaces que extienden de JpaRepository para interactuar con la base de datos H2.

service: Contiene toda la lógica de negocio (validaciones, formateo de nombres, cálculos de pedidos).

controller: Expone los endpoints REST y maneja las peticiones HTTP.

📝 Notas Adicionales
Formato de Nombres: El sistema aplica automáticamente "Capital Case" (ej: remera roja -> Remera Roja) al crear o
actualizar productos.

Manejo de Errores: Si una búsqueda no arroja resultados, el sistema devuelve un mensaje amigable ("No se encontraron
productos...") con listas vacías, evitando errores nulos en el frontend.