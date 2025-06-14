let shows = [];
let proposals = [];
let inboxMessages = [];
let loggedUser = null;
let currentProposal = null;
let autoRefreshInterval = null;

function showVisualAlert(message, type = "error") {
    const alertDiv = document.getElementById('visualAlert');
    alertDiv.textContent = message;
    alertDiv.className = 'visual-alert';
    if (type === "success") alertDiv.classList.add('success');
    if (type === "warning") alertDiv.classList.add('warning');
    alertDiv.classList.remove('hidden');
    setTimeout(() => {
        alertDiv.classList.add('hidden');
    }, 2600);
}

function login() {
    const user = document.getElementById('username').value.trim();
    const pass = document.getElementById('password').value;

    if (!user || !pass) {
        showVisualAlert("Please enter both username and password.", "warning");
        return;
    }

    // Show spinner inside button and hide text
    const btn = document.getElementById('loginBtn');
    btn.disabled = true;
    document.getElementById('loginBtnText').classList.add('hidden');
    document.getElementById('loginBtnSpinner').classList.remove('hidden');

    fetch('/api/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({username: user, password: pass})
    })
        .then(response => {
            if (!response.ok) throw new Error("Invalid login");
            return response.json();
        })
        .then(data => {
            loggedUser = user;
            document.getElementById('loginModal').classList.add('hidden');
            document.getElementById('mainContent').classList.remove('hidden');
            document.getElementById('profileName').textContent = `${user}`;
            document.getElementById('logoutBtn').style.display = 'inline';
            fetchDataAndLoad();
            startAutoRefresh();


        })
        .catch(error => {
            showVisualAlert("Access denied. Please check your credentials.", "error");
            console.error("Login error:", error);
        })
        .finally(() => {
            // Hide spinner and show text again
            document.getElementById('loginBtnSpinner').classList.add('hidden');
            document.getElementById('loginBtnText').classList.remove('hidden');
            btn.disabled = false;
        });
}

function fetchDataAndLoad() {
    fetch('/api/data')
        .then(response => {
            if (response.status === 401) {
                logout();
                return Promise.reject('Session expired');
            }
            if (!response.ok) throw new Error('Error in server answer.');
            return response.json();
        })
        .then(data => {
            shows = Array.isArray(data.shows) ? data.shows : [];
            proposals = Array.isArray(data.proposals) ? data.proposals : [];
            inboxMessages = Array.isArray(data.inbox) ? data.inbox : [];

            loadCalendar();
            loadProposals();
            loadInbox();
        })
        .catch(error => {
            if (error === 'Session expired') return;
            console.error('Error loading data:', error);
            showVisualAlert("Error loading data", "error");
        });
}

function startAutoRefresh() {
    if (autoRefreshInterval) {
        clearInterval(autoRefreshInterval);
    }

    autoRefreshInterval = setInterval(() => {
        showVisualAlert('Auto-refreshing data...', "success");
        fetchDataAndLoad();
    }, 60000);
}

function stopAutoRefresh() {
    if (autoRefreshInterval) {
        clearInterval(autoRefreshInterval);
        autoRefreshInterval = null;
    }
}

function loadCalendar() {
    const calendar = document.getElementById('calendarContent');
    if (!shows.length) {
        calendar.innerHTML = '<div class="empty">No scheduled shows.</div>';
        return;
    }

    // Ordenar shows por data
    const sortedShows = shows.sort((a, b) => new Date(a.date) - new Date(b.date));
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    // Usar o mesmo formato do calendário modal, mas com botão de download por cada show
    calendar.innerHTML = sortedShows.map(s => {
        const showDate = new Date(s.date);
        showDate.setHours(0, 0, 0, 0);

        const isUpcoming = showDate >= today;
        const isPast = showDate < today;

        return `<div class="calendar-show-item ${isPast ? 'past' : ''} ${isUpcoming ? 'upcoming' : ''}">
                    <div class="show-date-large">${s.date}</div>
                    <div class="show-city-large">${s.city}</div>
                    <div class="show-status ${isPast ? 'past' : 'upcoming'}">
                        ${isPast ? 'Past Show' : 'Upcoming Show'}
                    </div>
                </div>`;
    }).join('');
}

function loadProposals() {
    const list = document.getElementById('proposalList');
    if (!proposals.length) {
        list.innerHTML = '<li class="empty">No proposals available.</li>';
        return;
    }
    list.innerHTML = proposals.map(p =>
        `<li onclick="showProposal(${p.id})" title="${p.title}" class="proposal-item">
            <div class="proposal-title">${p.title}</div>
        </li>`
    ).join('');
}

function loadInbox() {
    const list = document.getElementById('inboxList');
    if (!inboxMessages.length) {
        list.innerHTML = '<li class="inbox-empty">No messages.</li>';
        return;
    }
    list.innerHTML = inboxMessages.map((msg, idx) =>
        `<li class="inbox-item" onclick="showMessageModal(${idx})" title="${msg.subject}">${msg.subject}</li>`
    ).join('');
}

function showProposal(id) {
    const proposal = proposals.find(p => p.id === id);
    if (!proposal) return;
    currentProposal = proposal;

    document.getElementById('proposalDetails').innerHTML = `
        <strong>Proposal ID:</strong> ${proposal.showProposalIdentifier}<br>
        <strong>Title:</strong> ${proposal.title}<br>
        <strong>Location:</strong> ${proposal.location}<br>
        <strong>Number of used drones:</strong> ${proposal.numberDrones}<br>
        <strong>Models:</strong> ${proposal.dronesModels.join('; ')}<br>
        <strong>Figures:</strong> ${proposal.figures.join('; ')}<br>
        <strong>Date:</strong> ${proposal.date}<br>
        <strong>Payment:</strong> ${proposal.payment} €<br>
        <strong>Duration:</strong> ${proposal.duration} min<br>
        <strong>Video:</strong> ${proposal.video ? `<a href="${proposal.video}" target="_blank">View Video</a>` : 'N/A'}<br>
        <strong>Report:</strong> ${proposal.report ? `<a href="${proposal.report}" target="_blank">View Report</a>` : 'N/A'}
    `;
    document.getElementById('proposalModal').classList.remove('hidden');
    document.getElementById('rejectionArea').style.display = 'none';
    document.getElementById('rejectionReason').value = '';
    document.getElementById('proposalModalButtons').classList.remove('hidden');
    document.getElementById('rejectionButtons').classList.add('hidden');
}

function closeProposalModal() {
    document.getElementById('proposalModal').classList.add('hidden');
}

function acceptProposal() {
    if (!currentProposal) return;

    // Mostrar loading
    const acceptBtn = document.querySelector('#proposalModalButtons button[onclick="acceptProposal()"]');
    if (acceptBtn) {
        acceptBtn.disabled = true;
        acceptBtn.textContent = 'Processing...';
    }

    fetch('/api/data', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            action: 'accept',
            proposalId: currentProposal.proposalId // Corrigido para enviar o proposalId correto
        })
    })
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return response.json();
        })
        .then(data => {
            if (data.success) {
                showVisualAlert(`Proposal accepted: ${currentProposal.title}`, "success");
                // Remover a proposta da lista local
                proposals = proposals.filter(p => p.id !== currentProposal.id);
                loadProposals();
                closeProposalModal();
            } else {
                showVisualAlert(`Failed to accept proposal: ${data.message}`, "error");
            }
        })
        .catch(error => {
            console.error('Error accepting proposal:', error);
            showVisualAlert("Error accepting proposal. Please try again.", "error");
        })
        .finally(() => {
            // Restaurar botão
            if (acceptBtn) {
                acceptBtn.disabled = false;
                acceptBtn.textContent = 'Accept';
            }
        });
}

function confirmRejection() {
    const reason = document.getElementById('rejectionReason').value.trim();
    if (!reason) {
        showVisualAlert('Please provide a reason for rejection.', "warning");
        return;
    }

    // Mostrar loading
    const rejectBtn = document.querySelector('#rejectionButtons button[onclick="confirmRejection()"]');
    if (rejectBtn) {
        rejectBtn.disabled = true;
        rejectBtn.textContent = 'Processing...';
    }

    fetch('/api/data', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({
            action: 'reject',
            proposalId: currentProposal.proposalId, // Corrigido para enviar o proposalId correto
            reason: reason
        })
    })
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return response.json();
        })
        .then(data => {
            if (data.success) {
                showVisualAlert(`Proposal rejected: ${currentProposal.title}\nReason: ${reason}`, "success");
                // Remover a proposta da lista local
                proposals = proposals.filter(p => p.id !== currentProposal.id);
                loadProposals();
                closeProposalModal();
            } else {
                showVisualAlert(`Failed to reject proposal: ${data.message}`, "error");
            }
        })
        .catch(error => {
            console.error('Error rejecting proposal:', error);
            showVisualAlert("Error rejecting proposal. Please try again.", "error");
        })
        .finally(() => {
            // Restaurar botão
            if (rejectBtn) {
                rejectBtn.disabled = false;
                rejectBtn.textContent = 'Confirm Rejection';
            }
        });
}

function showRejectionArea() {
    document.getElementById('rejectionArea').style.display = '';
    document.getElementById('proposalModalButtons').classList.add('hidden');
    document.getElementById('rejectionButtons').classList.remove('hidden');
    document.getElementById('rejectionReason').focus();
}

function hideRejectionArea() {
    document.getElementById('rejectionArea').style.display = 'none';
    document.getElementById('proposalModalButtons').classList.remove('hidden');
    document.getElementById('rejectionButtons').classList.add('hidden');
    document.getElementById('rejectionReason').value = '';
}

function showMessageModal(idx) {
    const msg = inboxMessages[idx];
    if (!msg) return;
    document.getElementById('messageContent').innerHTML =
        `<strong>${msg.subject}</strong><br><br>${msg.body}`;
    document.getElementById('messageModal').classList.remove('hidden');
}

function closeMessageModal() {
    document.getElementById('messageModal').classList.add('hidden');
}

function logout() {
    stopAutoRefresh();
    loggedUser = null;
    document.getElementById('mainContent').classList.add('hidden');
    document.getElementById('loginModal').classList.remove('hidden');
    document.getElementById('profileName').textContent = '';
    document.getElementById('logoutBtn').style.display = 'none';


    // Limpar campos de login
    document.getElementById('username').value = '';
    document.getElementById('password').value = '';
}

document.addEventListener('DOMContentLoaded', function () {
    document.getElementById('username').addEventListener('keydown', function (e) {
        if (e.key === 'Enter') login();
    });
    document.getElementById('password').addEventListener('keydown', function (e) {
        if (e.key === 'Enter') login();
    });
    document.getElementById('proposalModal').addEventListener('mousedown', function (e) {
        if (e.target === this) closeProposalModal();
    });
    document.getElementById('loginModal').addEventListener('mousedown', function (e) {
        if (e.target === this) e.preventDefault();
    });

    window.addEventListener('beforeunload', function () {
        stopAutoRefresh();
    });

    // Não restaurar mais sessão do localStorage
    // Em vez disso, tentar carregar dados e, se 401, mostrar login
    fetch('/api/data')
        .then(response => {
            if (response.status === 401) {
                document.getElementById('logoutBtn').style.display = 'none';
                document.getElementById('mainContent').classList.add('hidden');
                document.getElementById('loginModal').classList.remove('hidden');
                return;
            }
            document.getElementById('mainContent').classList.remove('hidden');
            document.getElementById('loginModal').classList.add('hidden');
            document.getElementById('logoutBtn').style.display = 'inline';
            return response.json();
        })
        .then(data => {
            if (!data) return;
            shows = Array.isArray(data.shows) ? data.shows : [];
            proposals = Array.isArray(data.proposals) ? data.proposals : [];
            inboxMessages = Array.isArray(data.inbox) ? data.inbox : [];
            loadCalendar();
            loadProposals();
            loadInbox();
            startAutoRefresh();
        })
        .catch(() => {
            // fallback: mostrar login
            document.getElementById('logoutBtn').style.display = 'none';
            document.getElementById('mainContent').classList.add('hidden');
            document.getElementById('loginModal').classList.remove('hidden');
        });
});

function downloadProposalPDF() {
    if (!currentProposal) {
        showVisualAlert("No proposal selected.", "warning");
        return;
    }
    // O conteúdo que queres exportar (podes ajustar se quiseres mais campos)
    const pdfContent = `Proposal: ${currentProposal.title}\n\n${currentProposal.proposalText ? currentProposal.proposalText : 'No proposal text available.'}`;

    // Usar jsPDF
    const {jsPDF} = window.jspdf;
    const doc = new jsPDF();

    doc.setFont('helvetica');
    doc.setFontSize(12);

    // Separa linhas grandes para evitar overflow
    const lines = doc.splitTextToSize(pdfContent, 180); // 180 mm de largura
    doc.text(lines, 15, 20);

    // Sugere um nome de ficheiro bonito!
    const filename = `Proposal_${currentProposal.showProposalIdentifier || currentProposal.id}.pdf`;

    doc.save(filename);
}

