function aggiungiCampo(id) {
    const contenitore = document.getElementById(id);
    const nuovo = contenitore.lastElementChild.cloneNode(true);
    nuovo.value = "";
    nuovo.required = false;
    contenitore.appendChild(nuovo);
}