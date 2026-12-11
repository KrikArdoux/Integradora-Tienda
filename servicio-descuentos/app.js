const express = require("express");

const app = express();

const PORT = process.env.PORT || 3000;

const descuentos = new Map([
    ["computadoras", 15],
    ["celulares", 10],
    ["accesorios", 5],
    ["videojuegos", 20]
]);

app.get("/", (req, res) => {
    res.status(200).json({
        message: "Servicio de descuentos funcionando correctamente"
    });
});

app.get("/discount", (req, res) => {

    const price = Number(req.query.price);
    const category = req.query.category;

    if (
        typeof req.query.price !== "string" ||
        !Number.isFinite(price) ||
        price <= 0 ||
        typeof category !== "string" ||
        category.trim() === ""
    ) {
        return res.status(400).json({
            message: "Precio o categoria incorrectos"
        });
    }

    const categoria = category.trim().toLowerCase();

    const discountPercentage = descuentos.get(categoria) ?? 0;

    const finalPrice = Number(
        (price * (100 - discountPercentage) / 100).toFixed(2)
    );

    return res.status(200).json({
        discountPercentage,
        finalPrice
    });

});

app.listen(PORT, () => {
    console.log(`Servicio de descuentos iniciado en el puerto ${PORT}`);
});