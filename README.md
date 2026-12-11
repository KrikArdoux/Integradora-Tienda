 Integradora Tienda

Proyecto de tienda compuesto por una API principal, un servicio de descuentos y un bot de Telegram.

 URL de los servicios

- **API principal (Spring Boot):** https://tienda-principal.onrender.com
- **Servicio de descuentos (Node.js):** https://tienda-descuentos.onrender.com
- **Bot de Telegram:** (@ricardo_tienda_bot)https://t.me/ricardo_tienda_bot

Ejecutar el bot

El bot se ejecuta localmente con Java desde IntelliJ IDEA.

1. Crear token.txt dentro de bot-telegram, junto a pom.xml, y colocar el token de BotFather en una sola línea.
2. Crear credenciales.txt en esa misma carpeta con este formato. usuario:contraseña

3. Abrir bot-telegram/src/main/java/bot/Main.java en IntelliJ IDEA.
4. Ejecutar el Main.
5. Dejar el programa corriendo para que el bot responda en Telegram.

Credenciales de prueba de Basic Auth

- **Usuario:** admin
- **Contraseña:** Tienda2026_Prueba

Descuentos por categoría

Categoría  Descuento 
| Computadoras | 15 % |
| Celulares | 10 % |
| Accesorios | 5 % |
| Videojuegos | 20 % |
