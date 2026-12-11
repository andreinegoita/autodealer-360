const TAB_TITLES = {
    inventory: ["Inventar Vehicule & Dotări Opționale", "Căutare multi-filtru JPQL, validare @ValidVin și dotări opționale Many-to-Many"],
    customers: ["Gestiunea Clienților", "Validare permis @ValidDriverLicense, căutare JPQL și integritate la ștergere"],
    advisors: ["Echipa de Consultanți de Vânzări", "Departamente, rate de comision și dezactivare prin JPQL @Modifying"],
    testdrives: ["Programări Test Drive", "Verificare automată a disponibilității și detecție conflict de interval orar"],
    contracts: ["Contracte de Vânzare & Analiză Financiară", "Tranzacție atomică 1:1 (@Transactional) și agregare venituri prin Native SQL"]
};

const state = {
    cars: [],
    features: [],
    customers: [],
    advisors: [],
    testDrives: [],
    contracts: []
};

function formatCurrency(val) {
    return new Intl.NumberFormat("ro-RO", { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(Number(val || 0)) + " EUR";
}

function showToast(message, type = "success") {
    const el = document.getElementById("toast");
    el.textContent = message;
    el.className = `toast ${type}`;
    clearTimeout(el._timer);
    el._timer = setTimeout(() => el.classList.add("hidden"), 5500);
}

async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    });
    if (response.status === 204) {
        return null;
    }
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        let msg = data.message || `HTTP Error ${response.status}`;
        if (data.fieldErrors) {
            const details = Object.entries(data.fieldErrors)
                .map(([field, err]) => `${field}: ${err}`)
                .join(" | ");
            msg = `${msg} -> ${details}`;
        }
        throw new Error(msg);
    }
    return data;
}

function initTabs() {
    document.querySelectorAll(".nav-btn").forEach(btn => {
        btn.addEventListener("click", () => {
            document.querySelectorAll(".nav-btn").forEach(b => b.classList.remove("active"));
            document.querySelectorAll(".tab-panel").forEach(p => p.classList.remove("active"));
            btn.classList.add("active");
            const tab = btn.dataset.tab;
            document.getElementById(`tab-${tab}`).classList.add("active");
            document.getElementById("pageTitle").textContent = TAB_TITLES[tab][0];
            document.getElementById("pageSubtitle").textContent = TAB_TITLES[tab][1];
        });
    });
}

function setDefaultTestDriveDate() {
    const future = new Date(Date.now() + 3 * 24 * 60 * 60 * 1000);
    future.setHours(14, 0, 0, 0);
    const localIso = new Date(future.getTime() - future.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
    document.getElementById("tdScheduledAt").value = localIso;
}

async function loadKpis() {
    const [stats, revenue] = await Promise.all([
        apiRequest("/api/cars/stats/by-status"),
        apiRequest("/api/contracts/analytics/revenue")
    ]);
    document.getElementById("kpiAvailable").textContent = stats.AVAILABLE ?? 0;
    document.getElementById("kpiSold").textContent = stats.SOLD ?? 0;
    document.getElementById("kpiRevenue").textContent = formatCurrency(revenue.totalPaidRevenue);
    document.getElementById("kpiCommissions").textContent = formatCurrency(revenue.totalPaidCommissions);
}

async function loadCars() {
    const params = new URLSearchParams();
    const keyword = document.getElementById("filterKeyword").value.trim();
    const fuel = document.getElementById("filterFuel").value;
    const status = document.getElementById("filterStatus").value;
    const maxPrice = document.getElementById("filterMaxPrice").value;
    if (keyword) params.set("keyword", keyword);
    if (fuel) params.set("fuelType", fuel);
    if (status) params.set("status", status);
    if (maxPrice) params.set("maxPrice", maxPrice);

    const query = params.toString() ? `?${params.toString()}` : "";
    state.cars = await apiRequest(`/api/cars${query}`);
    renderCars();
}

function renderCars() {
    const grid = document.getElementById("carsGrid");
    if (!state.cars.length) {
        grid.innerHTML = `<div class="card"><p class="hint">Niciun vehicul găsit pentru filtrele selectate.</p></div>`;
        return;
    }
    grid.innerHTML = state.cars.map(car => `
        <div class="car-card">
            <div class="car-top">
                <div>
                    <div class="car-title">${car.brand} ${car.model}</div>
                    <div class="car-vin">ID #${car.id} · VIN: ${car.vin}</div>
                </div>
                <span class="badge badge-${car.status}">${car.status}</span>
            </div>
            <div class="car-specs">
                <div>An: <strong>${car.manufactureYear}</strong></div>
                <div>Km: <strong>${Number(car.mileageKm).toLocaleString("ro-RO")} km</strong></div>
                <div>Combustibil: <strong>${car.fuelType}</strong></div>
                <div>Putere: <strong>${car.horsePower} CP · ${car.transmission}</strong></div>
            </div>
            <div class="chip-list">
                ${car.features.length
                    ? car.features.map(f => `<span class="chip">${f.name} (+${formatCurrency(f.extraPrice)})</span>`).join("")
                    : `<span class="chip">Fără dotări opționale</span>`}
            </div>
            <div class="car-price-row">
                <div>
                    <div class="price-main">${formatCurrency(car.totalConfiguredPrice)}</div>
                    <div class="price-sub">Bază: ${formatCurrency(car.basePrice)} + Dotări: ${formatCurrency(car.featuresTotalPrice)}</div>
                </div>
                ${car.status !== "SOLD"
                    ? `<button class="btn btn-danger btn-sm" onclick="deleteCar(${car.id})">Șterge</button>`
                    : ``}
            </div>
        </div>
    `).join("");
}

async function loadFeatures() {
    state.features = await apiRequest("/api/features");
    document.getElementById("featuresList").innerHTML = state.features
        .map(f => `<span class="chip">#${f.id} ${f.code} · ${f.name} (+${formatCurrency(f.extraPrice)})</span>`)
        .join("");
}

async function loadCustomers(keyword = "") {
    const query = keyword ? `?keyword=${encodeURIComponent(keyword)}` : "";
    state.customers = await apiRequest(`/api/customers${query}`);
    document.getElementById("customersTableBody").innerHTML = state.customers.map(c => `
        <tr>
            <td>#${c.id}</td>
            <td><strong>${c.firstName} ${c.lastName}</strong></td>
            <td>${c.email}</td>
            <td>${c.phone}</td>
            <td><code>${c.driverLicenseNumber}</code></td>
            <td><button class="btn btn-danger btn-sm" onclick="deleteCustomer(${c.id})">Șterge</button></td>
        </tr>
    `).join("");
}

async function loadAdvisors() {
    state.advisors = await apiRequest("/api/advisors");
    document.getElementById("advisorsTableBody").innerHTML = state.advisors.map(a => `
        <tr>
            <td>#${a.id}</td>
            <td><strong>${a.fullName}</strong></td>
            <td><code>${a.employeeCode}</code></td>
            <td>${a.department}</td>
            <td>${a.commissionRate}%</td>
            <td><span class="badge ${a.active ? "badge-ACTIVE" : "badge-INACTIVE"}">${a.active ? "ACTIVE" : "INACTIVE"}</span></td>
            <td>${a.active ? `<button class="btn btn-danger btn-sm" onclick="deactivateAdvisor(${a.id})">Dezactivează</button>` : "-"}</td>
        </tr>
    `).join("");
}

async function loadTestDrives() {
    state.testDrives = await apiRequest("/api/test-drives");
    document.getElementById("testDrivesTableBody").innerHTML = state.testDrives.map(td => `
        <tr>
            <td>#${td.id}</td>
            <td>${td.customerName}</td>
            <td>${td.carLabel}</td>
            <td>${td.salesAdvisorName}</td>
            <td>${td.scheduledAt.replace("T", " ").slice(0, 16)} (${td.durationMinutes}m)</td>
            <td>
                <span class="badge badge-${td.status}">${td.status}</span>
                ${td.feedbackNotes ? `<div class="price-sub">${td.feedbackNotes}</div>` : ""}
            </td>
            <td class="actions-cell">
                ${td.status === "SCHEDULED" ? `
                    <button class="btn btn-accent btn-sm" onclick="completeTestDrive(${td.id})">Finalizează</button>
                    <button class="btn btn-danger btn-sm" onclick="cancelTestDrive(${td.id})">Anulează</button>
                ` : "-"}
            </td>
        </tr>
    `).join("");
}

async function loadContracts() {
    state.contracts = await apiRequest("/api/contracts");
    document.getElementById("contractsTableBody").innerHTML = state.contracts.map(c => `
        <tr>
            <td><code>${c.contractNumber}</code></td>
            <td>${c.carLabel}</td>
            <td>${c.customerName}</td>
            <td><strong>${formatCurrency(c.finalPrice)}</strong></td>
            <td>${formatCurrency(c.advisorCommission)}</td>
            <td>${c.paymentMethod}</td>
            <td><span class="badge badge-${c.status}">${c.status}</span></td>
            <td>${c.status === "SIGNED" ? `<button class="btn btn-accent btn-sm" onclick="payContract(${c.id})">Confirmă Plată</button>` : "-"}</td>
        </tr>
    `).join("");
}

async function populateSelects() {
    const allCars = await apiRequest("/api/cars");
    const availableCars = allCars.filter(c => c.status !== "SOLD");
    const activeAdvisors = state.advisors.filter(a => a.active);

    const carOptions = availableCars.length
        ? availableCars.map(c => `<option value="${c.id}">#${c.id} ${c.brand} ${c.model} (${formatCurrency(c.totalConfiguredPrice)})</option>`).join("")
        : `<option value="">Niciun vehicul disponibil</option>`;

    document.getElementById("assignCarSelect").innerHTML = carOptions;
    document.getElementById("tdCarSelect").innerHTML = carOptions;
    document.getElementById("contractCarSelect").innerHTML = carOptions;

    document.getElementById("assignFeatureSelect").innerHTML = state.features
        .map(f => `<option value="${f.id}">#${f.id} ${f.name} (+${formatCurrency(f.extraPrice)})</option>`)
        .join("");

    const customerOpts = state.customers
        .map(c => `<option value="${c.id}">#${c.id} ${c.firstName} ${c.lastName}</option>`)
        .join("");
    document.getElementById("tdCustomerSelect").innerHTML = customerOpts;
    document.getElementById("contractCustomerSelect").innerHTML = customerOpts;

    const advisorOpts = activeAdvisors
        .map(a => `<option value="${a.id}">#${a.id} ${a.fullName} (${a.commissionRate}%)</option>`)
        .join("");
    document.getElementById("tdAdvisorSelect").innerHTML = advisorOpts;
    document.getElementById("contractAdvisorSelect").innerHTML = advisorOpts;
}

async function refreshAll() {
    try {
        await Promise.all([
            loadKpis(),
            loadCars(),
            loadFeatures(),
            loadCustomers(),
            loadAdvisors(),
            loadTestDrives(),
            loadContracts()
        ]);
        await populateSelects();
    } catch (err) {
        showToast(err.message, "error");
    }
}

// Actions
window.deleteCar = async (id) => {
    try {
        await apiRequest(`/api/cars/${id}`, { method: "DELETE" });
        showToast(`Vehiculul #${id} a fost șters din inventar.`);
        await refreshAll();
    } catch (err) { showToast(err.message, "error"); }
};

window.deleteCustomer = async (id) => {
    try {
        await apiRequest(`/api/customers/${id}`, { method: "DELETE" });
        showToast(`Clientul #${id} a fost șters.`);
        await refreshAll();
    } catch (err) { showToast(err.message, "error"); }
};

window.deactivateAdvisor = async (id) => {
    try {
        await apiRequest(`/api/advisors/${id}/deactivate`, { method: "PATCH" });
        showToast(`Consultantul #${id} a fost dezactivat.`);
        await refreshAll();
    } catch (err) { showToast(err.message, "error"); }
};

window.completeTestDrive = async (id) => {
    const feedback = prompt("Introduceți feedback-ul clientului (minim 5 caractere):", "Experiență excelentă, client interesat de ofertă.");
    if (!feedback) return;
    try {
        await apiRequest(`/api/test-drives/${id}/complete`, {
            method: "PATCH",
            body: JSON.stringify({ feedbackNotes: feedback })
        });
        showToast(`Test-drive-ul #${id} a fost finalizat.`);
        await refreshAll();
    } catch (err) { showToast(err.message, "error"); }
};

window.cancelTestDrive = async (id) => {
    try {
        await apiRequest(`/api/test-drives/${id}/cancel`, { method: "PATCH" });
        showToast(`Test-drive-ul #${id} a fost anulat.`);
        await refreshAll();
    } catch (err) { showToast(err.message, "error"); }
};

window.payContract = async (id) => {
    try {
        await apiRequest(`/api/contracts/${id}/pay`, { method: "PATCH" });
        showToast(`Plata contractului #${id} a fost confirmată (PAID)!`);
        await refreshAll();
    } catch (err) { showToast(err.message, "error"); }
};

function bindForms() {
    document.getElementById("refreshAllBtn").addEventListener("click", refreshAll);

    document.getElementById("applyCarFiltersBtn").addEventListener("click", () => loadCars().catch(e => showToast(e.message, "error")));
    document.getElementById("resetCarFiltersBtn").addEventListener("click", () => {
        document.getElementById("filterKeyword").value = "";
        document.getElementById("filterFuel").value = "";
        document.getElementById("filterStatus").value = "";
        document.getElementById("filterMaxPrice").value = "";
        loadCars().catch(e => showToast(e.message, "error"));
    });

    document.getElementById("createCarForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        fd.manufactureYear = Number(fd.manufactureYear);
        fd.mileageKm = Number(fd.mileageKm);
        fd.horsePower = Number(fd.horsePower);
        fd.price = Number(fd.price);
        try {
            const created = await apiRequest("/api/cars", { method: "POST", body: JSON.stringify(fd) });
            showToast(`Vehiculul ${created.brand} ${created.model} (#${created.id}) a fost adăugat!`);
            e.target.reset();
            await refreshAll();
        } catch (err) { showToast(err.message, "error"); }
    });

    document.getElementById("createFeatureForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        fd.extraPrice = Number(fd.extraPrice);
        try {
            const created = await apiRequest("/api/features", { method: "POST", body: JSON.stringify(fd) });
            showToast(`Dotarea ${created.name} a fost adăugată în catalog.`);
            e.target.reset();
            await refreshAll();
        } catch (err) { showToast(err.message, "error"); }
    });

    document.getElementById("assignFeatureForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        try {
            await apiRequest(`/api/cars/${fd.carId}/features/${fd.featureId}`, { method: "POST" });
            showToast(`Dotarea #${fd.featureId} a fost asociată vehiculului #${fd.carId}!`);
            await refreshAll();
        } catch (err) { showToast(err.message, "error"); }
    });

    document.getElementById("searchCustomersBtn").addEventListener("click", () => {
        const kw = document.getElementById("customerKeyword").value.trim();
        loadCustomers(kw).catch(e => showToast(e.message, "error"));
    });

    document.getElementById("createCustomerForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        try {
            const created = await apiRequest("/api/customers", { method: "POST", body: JSON.stringify(fd) });
            showToast(`Clientul ${created.firstName} ${created.lastName} a fost înregistrat!`);
            e.target.reset();
            await refreshAll();
        } catch (err) { showToast(err.message, "error"); }
    });

    document.getElementById("createAdvisorForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        fd.commissionRate = Number(fd.commissionRate);
        try {
            const created = await apiRequest("/api/advisors", { method: "POST", body: JSON.stringify(fd) });
            showToast(`Consultantul ${created.fullName} a fost adăugat!`);
            e.target.reset();
            await refreshAll();
        } catch (err) { showToast(err.message, "error"); }
    });

    document.getElementById("createTestDriveForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        const payload = {
            customerId: Number(fd.customerId),
            carListingId: Number(fd.carListingId),
            salesAdvisorId: Number(fd.salesAdvisorId),
            scheduledAt: fd.scheduledAt.length === 16 ? `${fd.scheduledAt}:00` : fd.scheduledAt,
            durationMinutes: Number(fd.durationMinutes)
        };
        try {
            const created = await apiRequest("/api/test-drives", { method: "POST", body: JSON.stringify(payload) });
            showToast(`Test-drive #${created.id} programat cu succes!`);
            await refreshAll();
        } catch (err) { showToast(err.message, "error"); }
    });

    document.getElementById("createContractForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        const payload = {
            carListingId: Number(fd.carListingId),
            customerId: Number(fd.customerId),
            salesAdvisorId: Number(fd.salesAdvisorId),
            discountAmount: Number(fd.discountAmount),
            paymentMethod: fd.paymentMethod
        };
        try {
            const created = await apiRequest("/api/contracts", { method: "POST", body: JSON.stringify(payload) });
            showToast(`Contract ${created.contractNumber} semnat! Preț final: ${formatCurrency(created.finalPrice)}, Mașină marcată SOLD.`);
            await refreshAll();
        } catch (err) { showToast(err.message, "error"); }
    });
}

document.addEventListener("DOMContentLoaded", () => {
    initTabs();
    setDefaultTestDriveDate();
    bindForms();
    refreshAll();
});
