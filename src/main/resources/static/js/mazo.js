// document.addEventListener("DOMContentLoaded", function () {
//   const controles = Array.from(document.querySelectorAll(".seleccion-carta"));
//   if (controles.length === 0) return;

//   const maxCartas = Number(document.body.dataset.maxCartas);
//   const maxCoste = Number(document.body.dataset.maxCoste);
//   const minElemento = Number(document.body.dataset.minElemento);

//   const contadorCartas = document.getElementById("contador-cartas");
//   const contadorCoste = document.getElementById("contador-coste");
//   const contadorFuego = document.getElementById("contador-fuego");
//   const contadorAgua = document.getElementById("contador-agua");
//   const contadorPlanta = document.getElementById("contador-planta");
//   const aviso = document.getElementById("aviso-seleccion");

//   function actualizar() {
//     const seleccionadas = controles.filter(function (control) { return control.checked; });
//     const cantidades = { Fuego: 0, Agua: 0, Planta: 0 };
//     let coste = 0;

//     seleccionadas.forEach(function (control) {
//       coste += Number(control.dataset.coste);
//       cantidades[control.dataset.elemento] = (cantidades[control.dataset.elemento] || 0) + 1;
//     });

//     contadorCartas.textContent = seleccionadas.length;
//     contadorCoste.textContent = coste;
//     contadorFuego.textContent = cantidades.Fuego;
//     contadorAgua.textContent = cantidades.Agua;
//     contadorPlanta.textContent = cantidades.Planta;

//     controles.forEach(function (control) {
//       if (!control.checked && seleccionadas.length >= maxCartas) control.disabled = true;
//       else control.disabled = false;
//     });

//     const valido = seleccionadas.length === maxCartas
//       && coste <= maxCoste
//       && cantidades.Fuego >= minElemento
//       && cantidades.Agua >= minElemento
//       && cantidades.Planta >= minElemento;

//     if (valido) {
//       aviso.hidden = true;
//     } else {
//       aviso.hidden = false;
//       aviso.textContent = seleccionadas.length > maxCartas
//         ? "No puedes elegir mas de " + maxCartas + " cartas."
//         : "Completa " + maxCartas + " cartas, el coste y los elementos.";
//     }
//   }

//   controles.forEach(function (control) {
//     control.addEventListener("change", actualizar);
//   });
//   actualizar();
// });
