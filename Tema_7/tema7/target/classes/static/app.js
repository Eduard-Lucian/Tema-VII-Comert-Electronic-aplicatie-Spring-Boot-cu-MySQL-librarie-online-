// =====================================================================
//  Interfața web a librăriei.
//  Pagina NU vorbește direct cu baza de date. Ea trimite cereri HTTP
//  către API-ul REST din Spring Boot (/api/carti), exact ca Postman,
//  și afișează răspunsurile JSON primite.
//
//  Pagina (fetch)  ->  Controller  ->  Service  ->  Repository  ->  MySQL
// =====================================================================

const API = "/api/carti";

const lista = document.getElementById("lista-carti");
const dialog = document.getElementById("dialog-carte");
const formCarte = document.getElementById("form-carte");
const notificare = document.getElementById("notificare");

// id-ul cărții pe care o edităm (null = adăugăm o carte nouă)
let idEditare = null;

// Câmpurile formularului (au același nume ca atributele din clasa Carte)
const CAMPURI = ["titlu", "autor", "gen", "anAparitie", "pret", "stoc", "isbn", "imagineUrl", "descriere"];


// ---------------------------------------------------------------------
//  1. CITIRE: GET /api/carti  (sau GET /api/carti?autor=...)
// ---------------------------------------------------------------------
async function incarcaCarti(criteriu, text) {
    let url = API;
    if (criteriu && text) {
        url += "?" + criteriu + "=" + encodeURIComponent(text);
    }

    try {
        const raspuns = await fetch(url);
        if (!raspuns.ok) {
            throw new Error("Cod HTTP " + raspuns.status);
        }
        const carti = await raspuns.json();
        afiseazaCarti(carti);
    } catch (eroare) {
        console.error(eroare);
        lista.innerHTML = `<p class="mesaj-gol">Cărțile nu au putut fi încărcate.
            Verifică dacă aplicația Spring Boot și MySQL (WampServer) sunt pornite.</p>`;
    }
}

function afiseazaCarti(carti) {
    const exemplare = carti.reduce((suma, c) => suma + (c.stoc || 0), 0);
    document.getElementById("nr-titluri").textContent =
        carti.length + (carti.length === 1 ? " titlu" : " titluri");
    document.getElementById("nr-exemplare").textContent =
        exemplare + " exemplare în stoc";

    if (carti.length === 0) {
        lista.innerHTML = `<p class="mesaj-gol">Nu am găsit nicio carte.</p>`;
        return;
    }

    lista.innerHTML = carti.map(cardCarte).join("");
}

// Construiește HTML-ul pentru o carte (un "card")
function cardCarte(c) {
    const coperta = c.imagineUrl
        ? `<img src="${esc(c.imagineUrl)}" alt="Coperta ${esc(c.titlu)}">`
        : `<div class="coperta-generata" style="--nuanta: ${(c.id * 47) % 360}">
               <span>${esc(c.titlu)}</span>
               <small>${esc(c.autor)}</small>
           </div>`;

    const stoc = c.stoc > 0
        ? `<span class="eticheta in-stoc">În stoc: ${c.stoc}</span>`
        : `<span class="eticheta epuizat">Stoc epuizat</span>`;

    const detalii = [c.gen, c.anAparitie].filter(Boolean).map(esc).join(" · ");

    return `
        <article class="card">
            <div class="coperta">${coperta}</div>
            <div class="card-continut">
                <h3>${esc(c.titlu)}</h3>
                <p class="autor">${esc(c.autor)}</p>
                <p class="detalii">${detalii}</p>
                <p class="descriere">${esc(c.descriere || "")}</p>
                <div class="pret-stoc">
                    <span class="pret">${Number(c.pret).toFixed(2)} lei</span>
                    ${stoc}
                </div>
                <div class="actiuni">
                    <button class="buton mic secundar" data-actiune="editeaza" data-id="${c.id}">Editează</button>
                    <button class="buton mic pericol" data-actiune="sterge" data-id="${c.id}">Șterge</button>
                </div>
            </div>
        </article>`;
}


// ---------------------------------------------------------------------
//  2. ADĂUGARE / MODIFICARE: POST /api/carti  sau  PUT /api/carti/{id}
// ---------------------------------------------------------------------
function deschideFormular(carte) {
    formCarte.reset();
    stergeErori();

    idEditare = carte ? carte.id : null;
    document.getElementById("titlu-dialog").textContent =
        carte ? "Editează cartea" : "Adaugă o carte";

    if (carte) {
        CAMPURI.forEach(camp => {
            document.getElementById(camp).value = carte[camp] ?? "";
        });
    }
    dialog.showModal();
}

// Citește datele din formular și construiește obiectul trimis ca JSON
function citesteFormular() {
    const text = id => document.getElementById(id).value.trim();
    const numar = id => (text(id) === "" ? null : Number(text(id)));

    return {
        titlu: text("titlu"),
        autor: text("autor"),
        gen: text("gen") || null,
        anAparitie: numar("anAparitie"),
        pret: numar("pret"),
        stoc: numar("stoc"),
        isbn: text("isbn") || null,
        imagineUrl: text("imagineUrl") || null,
        descriere: text("descriere") || null
    };
}

formCarte.addEventListener("submit", async (event) => {
    event.preventDefault();
    stergeErori();

    const carte = citesteFormular();
    const url = idEditare ? `${API}/${idEditare}` : API;
    const metoda = idEditare ? "PUT" : "POST";

    try {
        const raspuns = await fetch(url, {
            method: metoda,
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(carte)
        });

        if (raspuns.ok) {
            dialog.close();
            arataNotificare(idEditare ? "Cartea a fost modificată." : "Cartea a fost adăugată.");
            await incarcaCarti();
            return;
        }

        // Eroare: citim JSON-ul trimis de GestionareErori.java
        const eroare = await raspuns.json().catch(() => null);

        if (raspuns.status === 400 && eroare && eroare.detalii) {
            // 400: afișăm mesajul sub fiecare câmp greșit
            Object.entries(eroare.detalii).forEach(([camp, mesaj]) => arataEroareCamp(camp, mesaj));
        } else if (raspuns.status === 409) {
            // 409: ISBN duplicat
            arataEroareCamp("isbn", eroare ? eroare.mesaj : "ISBN duplicat.");
        } else {
            arataNotificare(eroare && eroare.mesaj ? eroare.mesaj : "A apărut o eroare.", true);
        }
    } catch (e) {
        console.error(e);
        arataNotificare("Serverul nu răspunde.", true);
    }
});


// ---------------------------------------------------------------------
//  3. EDITARE și ȘTERGERE (butoanele de pe fiecare card)
// ---------------------------------------------------------------------
lista.addEventListener("click", async (event) => {
    const buton = event.target.closest("button[data-actiune]");
    if (!buton) return;

    const id = buton.dataset.id;

    if (buton.dataset.actiune === "editeaza") {
        // GET /api/carti/{id} -> completăm formularul cu datele cărții
        const raspuns = await fetch(`${API}/${id}`);
        if (raspuns.ok) {
            deschideFormular(await raspuns.json());
        } else {
            arataNotificare("Cartea nu mai există.", true);
            await incarcaCarti();
        }
    }

    if (buton.dataset.actiune === "sterge") {
        if (!confirm("Sigur vrei să ștergi această carte?")) return;

        // DELETE /api/carti/{id}  -> răspuns 204 No Content
        const raspuns = await fetch(`${API}/${id}`, { method: "DELETE" });
        if (raspuns.ok) {
            arataNotificare("Cartea a fost ștearsă.");
        } else {
            arataNotificare("Cartea nu a putut fi ștearsă.", true);
        }
        await incarcaCarti();
    }
});


// ---------------------------------------------------------------------
//  4. Căutare și butoane
// ---------------------------------------------------------------------
document.getElementById("form-cautare").addEventListener("submit", (event) => {
    event.preventDefault();
    const criteriu = document.getElementById("criteriu").value;
    const text = document.getElementById("text-cautare").value.trim();
    incarcaCarti(criteriu, text);
});

document.getElementById("btn-toate").addEventListener("click", () => {
    document.getElementById("text-cautare").value = "";
    incarcaCarti();
});

document.getElementById("btn-adauga").addEventListener("click", () => deschideFormular(null));
document.getElementById("btn-anuleaza").addEventListener("click", () => dialog.close());


// ---------------------------------------------------------------------
//  Funcții ajutătoare
// ---------------------------------------------------------------------

// Protecție XSS: textul venit din baza de date este afișat ca text, nu ca HTML
function esc(valoare) {
    return String(valoare ?? "").replace(/[&<>"']/g, ch => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;"
    })[ch]);
}

function arataEroareCamp(camp, mesaj) {
    const element = formCarte.querySelector(`.eroare[data-camp="${camp}"]`);
    if (element) {
        element.textContent = mesaj;
        document.getElementById(camp).classList.add("invalid");
    } else {
        arataNotificare(mesaj, true);
    }
}

function stergeErori() {
    formCarte.querySelectorAll(".eroare").forEach(el => (el.textContent = ""));
    formCarte.querySelectorAll(".invalid").forEach(el => el.classList.remove("invalid"));
}

let temporizator;
function arataNotificare(mesaj, esteEroare = false) {
    notificare.textContent = mesaj;
    notificare.className = "notificare vizibila" + (esteEroare ? " eroare" : "");
    clearTimeout(temporizator);
    temporizator = setTimeout(() => (notificare.className = "notificare"), 3000);
}


// La deschiderea paginii încărcăm toate cărțile
incarcaCarti();
