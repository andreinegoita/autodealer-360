const LABELS = {
    fuel: { PETROL: "Benzină", DIESEL: "Diesel", HYBRID: "Hibrid", PLUG_IN_HYBRID: "Plug-in Hibrid", ELECTRIC: "Electric" },
    transmission: { AUTOMATIC: "Automată", MANUAL: "Manuală" },
    carStatus: { AVAILABLE: "Disponibil", RESERVED: "Rezervat", SOLD: "Vândut" },
    category: { SAFETY: "Siguranță", COMFORT: "Confort", TECHNOLOGY: "Tehnologie", PERFORMANCE: "Performanță", EXTERIOR: "Exterior" },
    department: { NEW_CARS: "Mașini noi", CERTIFIED_PRE_OWNED: "Rulate certificate", LUXURY: "Luxury", ELECTRIC: "Electrice", FLEET: "Flote" },
    tdStatus: { SCHEDULED: "Programat", COMPLETED: "Finalizat", CANCELLED: "Anulat", NO_SHOW: "Neprezentare" },
    payment: { CASH: "Numerar", BANK_TRANSFER: "Transfer bancar", LEASING: "Leasing", AUTO_LOAN: "Credit auto" },
    contractStatus: { SIGNED: "Semnat", PAID: "Plătit", CANCELLED: "Anulat" }
};

const state = {
    cars: [],
    features: [],
    customers: [],
    advisors: [],
    testDrives: [],
    contracts: []
};

function formatEur(value) {
    return new Intl.NumberFormat("ro-RO", { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(Number(value || 0)) + " EUR";
}

function showAlert(message, type = "success") {
    const openModalEl = document.querySelector(".modal:not(.hidden) .modal-dialog");
    if (type === "error" && openModalEl) {
        let errBox = openModalEl.querySelector(".modal-error");
        if (!errBox) {
            errBox = document.createElement("div");
            errBox.className = "modal-error";
            openModalEl.querySelector(".modal-header").insertAdjacentElement("afterend", errBox);
        }
        errBox.textContent = message;
        return;
    }
    const el = document.getElementById("alertBox");
    el.textContent = message;
    el.className = `alert ${type}`;
    clearTimeout(el._timer);
    el._timer = setTimeout(() => el.classList.add("hidden"), 6000);
}

window.openModal = function (id) {
    const modal = document.getElementById(id);
    const prevErr = modal.querySelector(".modal-error");
    if (prevErr) prevErr.remove();
    modal.classList.remove("hidden");
};

window.closeModal = function (id) {
    const modal = document.getElementById(id);
    const prevErr = modal.querySelector(".modal-error");
    if (prevErr) prevErr.remove();
    modal.classList.add("hidden");
};

async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    });
    if (response.status === 204) return null;
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        let msg = data.message || `Eroare HTTP ${response.status}`;
        if (data.fieldErrors) {
            const details = Object.entries(data.fieldErrors).map(([k, v]) => `${k}: ${v}`).join("; ");
            msg = `${msg} (${details})`;
        }
        throw new Error(msg);
    }
    return data;
}

function initNavigation() {
    document.querySelectorAll(".tab-btn").forEach(btn => {
        btn.addEventListener("click", () => {
            document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
            document.querySelectorAll(".section").forEach(s => s.classList.remove("active"));
            btn.classList.add("active");
            document.getElementById(`tab-${btn.dataset.tab}`).classList.add("active");
        });
    });

    document.querySelectorAll(".modal").forEach(modal => {
        modal.addEventListener("click", (e) => {
            if (e.target === modal) modal.classList.add("hidden");
        });
    });
}

function setDefaultTestDriveDate() {
    const dt = new Date(Date.now() + 3 * 24 * 60 * 60 * 1000);
    dt.setHours(14, 0, 0, 0);
    const iso = new Date(dt.getTime() - dt.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
    document.getElementById("tdScheduledAt").value = iso;
}

async function loadSummary() {
    const [stats, revenue] = await Promise.all([
        apiRequest("/api/cars/stats/by-status"),
        apiRequest("/api/contracts/analytics/revenue")
    ]);
    document.getElementById("kpiAvailable").textContent = stats.AVAILABLE ?? 0;
    document.getElementById("kpiSold").textContent = stats.SOLD ?? 0;
    document.getElementById("kpiRevenue").textContent = formatEur(revenue.totalPaidRevenue);
    document.getElementById("kpiCommissions").textContent = formatEur(revenue.totalPaidCommissions);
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

    const qs = params.toString() ? `?${params.toString()}` : "";
    state.cars = await apiRequest(`/api/cars${qs}`);
    const tbody = document.getElementById("carsTableBody");
    if (!state.cars.length) {
        tbody.innerHTML = `<tr><td colspan="6" class="empty-row">Nu există vehicule pentru criteriile selectate.</td></tr>`;
        return;
    }
    tbody.innerHTML = state.cars.map(car => `
        <tr>
            <td>
                <div class="cell-title">${car.brand} ${car.model}</div>
                <div class="cell-sub mono">${car.vin}</div>
            </td>
            <td>
                <div>${car.manufactureYear} · ${Number(car.mileageKm).toLocaleString("ro-RO")} km</div>
                <div class="cell-sub">${LABELS.fuel[car.fuelType] || car.fuelType} · ${LABELS.transmission[car.transmission] || car.transmission} · ${car.horsePower} CP</div>
            </td>
            <td>
                <div class="tag-list">
                    ${car.features.length
                        ? car.features.map(f => `<span class="tag">${f.name}</span>`).join("")
                        : `<span class="cell-sub">Standard</span>`}
                </div>
            </td>
            <td>
                <div class="cell-title">${formatEur(car.totalConfiguredPrice)}</div>
                <div class="cell-sub">Bază ${formatEur(car.basePrice)}</div>
            </td>
            <td><span class="status status-${car.status}">${LABELS.carStatus[car.status] || car.status}</span></td>
            <td class="col-right">
                ${car.status !== "SOLD"
                    ? `<button class="btn btn-danger-link" onclick="deleteCar(${car.id})">Șterge</button>`
                    : `<span class="cell-sub">—</span>`}
            </td>
        </tr>
    `).join("");
}

async function loadFeatures() {
    state.features = await apiRequest("/api/features");
    const tbody = document.getElementById("featuresTableBody");
    if (!state.features.length) {
        tbody.innerHTML = `<tr><td colspan="4" class="empty-row">Nu există dotări în catalog.</td></tr>`;
        return;
    }
    tbody.innerHTML = state.features.map(f => `
        <tr>
            <td class="mono">${f.code}</td>
            <td class="cell-title">${f.name}</td>
            <td>${LABELS.category[f.category] || f.category}</td>
            <td class="col-right"><strong>${formatEur(f.extraPrice)}</strong></td>
        </tr>
    `).join("");
}

async function loadCustomers(keyword = "") {
    const qs = keyword ? `?keyword=${encodeURIComponent(keyword)}` : "";
    state.customers = await apiRequest(`/api/customers${qs}`);
    const tbody = document.getElementById("customersTableBody");
    if (!state.customers.length) {
        tbody.innerHTML = `<tr><td colspan="5" class="empty-row">Nu există clienți înregistrați.</td></tr>`;
        return;
    }
    tbody.innerHTML = state.customers.map(c => `
        <tr>
            <td class="cell-title">${c.firstName} ${c.lastName}</td>
            <td>${c.email}</td>
            <td>${c.phone}</td>
            <td class="mono">${c.driverLicenseNumber}</td>
            <td class="col-right">
                <button class="btn btn-danger-link" onclick="deleteCustomer(${c.id})">Șterge</button>
            </td>
        </tr>
    `).join("");
}

async function loadAdvisors() {
    state.advisors = await apiRequest("/api/advisors");
    const tbody = document.getElementById("advisorsTableBody");
    tbody.innerHTML = state.advisors.map(a => `
        <tr>
            <td class="cell-title">${a.fullName}</td>
            <td class="mono">${a.employeeCode}</td>
            <td>${a.email}</td>
            <td>${LABELS.department[a.department] || a.department}</td>
            <td>${a.commissionRate}%</td>
            <td><span class="status ${a.active ? "status-ACTIVE" : "status-INACTIVE"}">${a.active ? "Activ" : "Inactiv"}</span></td>
            <td class="col-right">
                ${a.active
                    ? `<button class="btn btn-danger-link" onclick="deactivateAdvisor(${a.id})">Dezactivează</button>`
                    : `<span class="cell-sub">—</span>`}
            </td>
        </tr>
    `).join("");
}

async function loadTestDrives() {
    state.testDrives = await apiRequest("/api/test-drives");
    const tbody = document.getElementById("testDrivesTableBody");
    if (!state.testDrives.length) {
        tbody.innerHTML = `<tr><td colspan="6" class="empty-row">Nu există programări de test-drive momentan.</td></tr>`;
        return;
    }
    tbody.innerHTML = state.testDrives.map(td => `
        <tr>
            <td>
                <div class="cell-title">${td.scheduledAt.replace("T", " ").slice(0, 16)}</div>
                <div class="cell-sub">${td.durationMinutes} min</div>
            </td>
            <td>${td.customerName}</td>
            <td>${td.carLabel}</td>
            <td>${td.salesAdvisorName}</td>
            <td>
                <span class="status status-${td.status}">${LABELS.tdStatus[td.status] || td.status}</span>
                ${td.feedbackNotes ? `<div class="cell-sub">${td.feedbackNotes}</div>` : ""}
            </td>
            <td class="col-right">
                ${td.status === "SCHEDULED" ? `
                    <div class="actions-inline">
                        <button class="btn btn-action" onclick="completeTestDrive(${td.id})">Finalizează</button>
                        <button class="btn btn-danger-link" onclick="cancelTestDrive(${td.id})">Anulează</button>
                    </div>
                ` : `<span class="cell-sub">—</span>`}
            </td>
        </tr>
    `).join("");
}

async function loadContracts() {
    state.contracts = await apiRequest("/api/contracts");
    const tbody = document.getElementById("contractsTableBody");
    if (!state.contracts.length) {
        tbody.innerHTML = `<tr><td colspan="9" class="empty-row">Nu există contracte emise momentan.</td></tr>`;
        return;
    }
    tbody.innerHTML = state.contracts.map(c => `
        <tr>
            <td class="mono">${c.contractNumber}</td>
            <td>${c.carLabel}</td>
            <td>${c.customerName}</td>
            <td>${c.salesAdvisorName}</td>
            <td class="cell-title">${formatEur(c.finalPrice)}</td>
            <td>${formatEur(c.advisorCommission)}</td>
            <td>${LABELS.payment[c.paymentMethod] || c.paymentMethod}</td>
            <td><span class="status status-${c.status}">${LABELS.contractStatus[c.status] || c.status}</span></td>
            <td class="col-right">
                ${c.status === "SIGNED"
                    ? `<button class="btn btn-action" onclick="payContract(${c.id})">Marchează plătit</button>`
                    : `<span class="cell-sub">—</span>`}
            </td>
        </tr>
    `).join("");
}

async function populateSelects() {
    const allCars = await apiRequest("/api/cars");
    const availableCars = allCars.filter(c => c.status !== "SOLD");
    const activeAdvisors = state.advisors.filter(a => a.active);

    const carOpts = availableCars.length
        ? availableCars.map(c => `<option value="${c.id}">${c.brand} ${c.model} (${c.manufactureYear}) — ${formatEur(c.totalConfiguredPrice)}</option>`).join("")
        : `<option value="">Niciun vehicul disponibil</option>`;

    document.getElementById("assignCarSelect").innerHTML = carOpts;
    document.getElementById("tdCarSelect").innerHTML = carOpts;
    document.getElementById("contractCarSelect").innerHTML = carOpts;

    document.getElementById("assignFeatureSelect").innerHTML = state.features
        .map(f => `<option value="${f.id}">${f.name} (+${formatEur(f.extraPrice)})</option>`)
        .join("");

    const customerOpts = state.customers
        .map(c => `<option value="${c.id}">${c.firstName} ${c.lastName} (${c.email})</option>`)
        .join("");
    document.getElementById("tdCustomerSelect").innerHTML = customerOpts;
    document.getElementById("contractCustomerSelect").innerHTML = customerOpts;

    const advisorOpts = activeAdvisors
        .map(a => `<option value="${a.id}">${a.fullName} — ${a.commissionRate}%</option>`)
        .join("");
    document.getElementById("tdAdvisorSelect").innerHTML = advisorOpts;
    document.getElementById("contractAdvisorSelect").innerHTML = advisorOpts;
}

async function refreshAll() {
    try {
        await Promise.all([
            loadSummary(),
            loadCars(),
            loadFeatures(),
            loadCustomers(),
            loadAdvisors(),
            loadTestDrives(),
            loadContracts()
        ]);
        await populateSelects();
    } catch (err) {
        showAlert(err.message, "error");
    }
}

window.deleteCar = async (id) => {
    if (!confirm("Sigur doriți să ștergeți acest vehicul din stoc?")) return;
    try {
        await apiRequest(`/api/cars/${id}`, { method: "DELETE" });
        showAlert("Vehiculul a fost șters din stoc.");
        await refreshAll();
    } catch (err) { showAlert(err.message, "error"); }
};

window.deleteCustomer = async (id) => {
    if (!confirm("Sigur doriți să ștergeți acest client?")) return;
    try {
        await apiRequest(`/api/customers/${id}`, { method: "DELETE" });
        showAlert("Clientul a fost șters.");
        await refreshAll();
    } catch (err) { showAlert(err.message, "error"); }
};

window.deactivateAdvisor = async (id) => {
    try {
        await apiRequest(`/api/advisors/${id}/deactivate`, { method: "PATCH" });
        showAlert("Consultantul a fost dezactivat.");
        await refreshAll();
    } catch (err) { showAlert(err.message, "error"); }
};

window.completeTestDrive = async (id) => {
    const notes = prompt("Introduceți observațiile din urma test-drive-ului:", "Client mulțumit de ținuta de drum, solicită ofertă de finanțare.");
    if (!notes) return;
    try {
        await apiRequest(`/api/test-drives/${id}/complete`, {
            method: "PATCH",
            body: JSON.stringify({ feedbackNotes: notes })
        });
        showAlert("Programarea de test-drive a fost finalizată.");
        await refreshAll();
    } catch (err) { showAlert(err.message, "error"); }
};

window.cancelTestDrive = async (id) => {
    try {
        await apiRequest(`/api/test-drives/${id}/cancel`, { method: "PATCH" });
        showAlert("Programarea de test-drive a fost anulată.");
        await refreshAll();
    } catch (err) { showAlert(err.message, "error"); }
};

window.payContract = async (id) => {
    try {
        await apiRequest(`/api/contracts/${id}/pay`, { method: "PATCH" });
        showAlert("Contractul a fost marcat ca plătit.");
        await refreshAll();
    } catch (err) { showAlert(err.message, "error"); }
};

function bindEvents() {
    document.getElementById("applyCarFiltersBtn").addEventListener("click", () => loadCars().catch(e => showAlert(e.message, "error")));
    document.getElementById("resetCarFiltersBtn").addEventListener("click", () => {
        document.getElementById("filterKeyword").value = "";
        document.getElementById("filterFuel").value = "";
        document.getElementById("filterStatus").value = "";
        document.getElementById("filterMaxPrice").value = "";
        loadCars().catch(e => showAlert(e.message, "error"));
    });

    document.getElementById("searchCustomersBtn").addEventListener("click", () => {
        loadCustomers(document.getElementById("customerKeyword").value.trim()).catch(e => showAlert(e.message, "error"));
    });

    document.getElementById("createCarForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        fd.manufactureYear = Number(fd.manufactureYear);
        fd.mileageKm = Number(fd.mileageKm);
        fd.horsePower = Number(fd.horsePower);
        fd.price = Number(fd.price);
        try {
            const c = await apiRequest("/api/cars", { method: "POST", body: JSON.stringify(fd) });
            closeModal("addCarModal");
            e.target.reset();
            showAlert(`Vehiculul ${c.brand} ${c.model} a fost adăugat în stoc.`);
            await refreshAll();
        } catch (err) { showAlert(err.message, "error"); }
    });

    document.getElementById("createFeatureForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        fd.extraPrice = Number(fd.extraPrice);
        try {
            const f = await apiRequest("/api/features", { method: "POST", body: JSON.stringify(fd) });
            closeModal("addFeatureModal");
            e.target.reset();
            showAlert(`Dotarea "${f.name}" a fost adăugată în catalog.`);
            await refreshAll();
        } catch (err) { showAlert(err.message, "error"); }
    });

    document.getElementById("assignFeatureForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        try {
            await apiRequest(`/api/cars/${fd.carId}/features/${fd.featureId}`, { method: "POST" });
            closeModal("assignFeatureModal");
            showAlert("Dotarea a fost adăugată pe vehicul.");
            await refreshAll();
        } catch (err) { showAlert(err.message, "error"); }
    });

    document.getElementById("createCustomerForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        try {
            const c = await apiRequest("/api/customers", { method: "POST", body: JSON.stringify(fd) });
            closeModal("addCustomerModal");
            e.target.reset();
            showAlert(`Clientul ${c.firstName} ${c.lastName} a fost înregistrat.`);
            await refreshAll();
        } catch (err) { showAlert(err.message, "error"); }
    });

    document.getElementById("createAdvisorForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const fd = Object.fromEntries(new FormData(e.target).entries());
        fd.commissionRate = Number(fd.commissionRate);
        try {
            const a = await apiRequest("/api/advisors", { method: "POST", body: JSON.stringify(fd) });
            closeModal("addAdvisorModal");
            e.target.reset();
            showAlert(`Consultantul ${a.fullName} a fost adăugat.`);
            await refreshAll();
        } catch (err) { showAlert(err.message, "error"); }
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
            await apiRequest("/api/test-drives", { method: "POST", body: JSON.stringify(payload) });
            closeModal("addTestDriveModal");
            showAlert("Programarea de test-drive a fost înregistrată.");
            await refreshAll();
        } catch (err) { showAlert(err.message, "error"); }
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
            const c = await apiRequest("/api/contracts", { method: "POST", body: JSON.stringify(payload) });
            closeModal("addContractModal");
            showAlert(`Contractul ${c.contractNumber} a fost emis pentru ${formatEur(c.finalPrice)}.`);
            await refreshAll();
        } catch (err) { showAlert(err.message, "error"); }
    });
}

document.addEventListener("DOMContentLoaded", () => {
    initNavigation();
    setDefaultTestDriveDate();
    bindEvents();
    refreshAll();
});
