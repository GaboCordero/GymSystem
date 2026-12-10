// Función para previsualizar la imagen de un producto.
function mostrarImagen(input) {

    const preview = document.getElementById("imagenPreview");
    const maximo = 5 * 1024 * 1024;
    const tiposPermitidos = ["image/jpeg", "image/png"];

    if (!preview) {
        return;
    }

    if (!preview.hasAttribute("data-original")) {
        preview.dataset.original = preview.getAttribute("src") || "";
    }

    function restaurarImagen() {
        if (preview.dataset.original) {
            preview.src = preview.dataset.original;
            preview.classList.remove("d-none");
        } else {
            preview.removeAttribute("src");
            preview.classList.add("d-none");
        }
    }

    if (!input.files || !input.files[0]) {
        restaurarImagen();
        return;
    }

    const imagen = input.files[0];

    // Validar formato.
    if (!tiposPermitidos.includes(imagen.type)) {
        alert(input.dataset.errorType);
        input.value = "";
        restaurarImagen();
        return;
    }

    // Validar tamaño.
    if (imagen.size > maximo) {
        alert(input.dataset.errorSize);
        input.value = "";
        restaurarImagen();
        return;
    }

    // Generar vista previa.
    const lector = new FileReader();

    lector.onload = function (e) {
        if (input.files[0] !== imagen) {
            return;
        }

        preview.src = e.target.result;
        preview.classList.remove("d-none");
    };

    lector.readAsDataURL(imagen);
}