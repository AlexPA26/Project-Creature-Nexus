const maxCartas = Number(document.body.dataset.maxCartas)
const maxCoste = Number(document.body.dataset.maxCoste)
const selecciones = document.querySelectorAll('.seleccion-carta')
const contadorCartas = document.getElementById('contador-cartas')
const contadorCoste = document.getElementById('contador-coste')
const contadorFuego = document.getElementById('contador-fuego')
const contadorAgua = document.getElementById('contador-agua')
const contadorPlanta = document.getElementById('contador-planta')
const avisoNueve = document.getElementById('aviso-nueve')

function actualizarContadores()
{
    let cartas = 0
    let coste = 0
    let fuego = 0
    let agua = 0
    let planta = 0
    // let electrico = 0

    selecciones.forEach(function (seleccion)
    {
        if (seleccion.checked)
        {
            cartas++
            coste += Number(seleccion.dataset.coste)
            if (seleccion.dataset.elemento === 'Fuego') fuego++
            if (seleccion.dataset.elemento === 'Agua') agua++
            if (seleccion.dataset.elemento === 'Planta') planta++
            // if (seleccion.dataset.elemento === 'Eléctrico' electrico++)
        }
    })

    contadorCartas.textContent = cartas
    contadorCoste.textContent = coste
    contadorFuego.textContent = fuego
    contadorAgua.textContent = agua
    contadorPlanta.textContent = planta
    // contadorElectrico.textContent = electrico

    selecciones.forEach(function (seleccion)
    {
        if (seleccion.checked)
        {
            seleccion.disabled = false
        }
        else
        {
            const costeCarta = Number(seleccion.dataset.coste)
            const superaCartas = cartas >= maxCartas
            const superaCoste = coste + costeCarta > maxCoste
            seleccion.disabled = superaCartas || superaCoste
        }
    })
    avisoNueve.hidden = cartas < maxCartas
}


selecciones.forEach(function (seleccion)
{
    seleccion.addEventListener('change', actualizarContadores)
})


actualizarContadores()