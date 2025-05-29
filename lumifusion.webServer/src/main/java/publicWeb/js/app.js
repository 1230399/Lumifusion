// Simulated data
const shows = [
    {date: '05/25/2025', city: 'São Paulo'},
    {date: '05/30/2025', city: 'Rio de Janeiro'},
    {date: '06/10/2025', city: 'Curitiba'}
];

let proposals = [
    {
        id: 1,
        title: 'Show in Curitiba',
        details: {
            location: 'Curitiba',
            date: '06/10/2025',
            payment: '$5000',
            notes: 'Main stage, rider included'
        }
    },
    {
        id: 2,
        title: 'Show in BH',
        details: {
            location: 'Belo Horizonte',
            date: '06/15/2025',
            payment: '$7000',
            notes: 'Private event, sound included'
        }
    }
];

let currentProposal = null;
let loggedUser = null;

// Login
function login() {
    const user = document.getElementById('username').value.trim();
    const pass = document.getElementById('password').value;
    if (user && pass && user === 'admin' && pass === '1234') {
        loggedUser = user;
        document.getElementById('loginModal').classList.add('hidden');
        document.getElementById('mainContent').classList.remove('hidden');
        document.getElementById('profileName').textContent = `${user}`;
        loadCalendar();
        loadProposals();
        loadInbox();
    } else {
        alert('Incorrect username or password!');
    }
}

// Load calendar
function loadCalendar() {
    const calendar = document.getElementById('calendarContent');
    if (!shows.length) {
        calendar.innerHTML = '<div class="empty">No scheduled shows.</div>';
        return;
    }
    calendar.innerHTML = shows.map(s =>
        `<div class="calendar-item">${s.date} - ${s.city}</div>`
    ).join('');
}

// Load proposals
function loadProposals() {
    const list = document.getElementById('proposalList');
    if (!proposals.length) {
        list.innerHTML = '<li class="empty">No proposals available.</li>';
        return;
    }
    list.innerHTML = proposals.map(p =>
        `<li onclick="showProposal(${p.id})">${p.title}</li>`
    ).join('');
}

// Load inbox
function loadInbox() {
    const list = document.getElementById('inboxList');
    if (!inboxMessages.length) {
        list.innerHTML = '<li class="inbox-empty">No messages.</li>';
        return;
    }
    list.innerHTML = inboxMessages.map((msg, idx) =>
        `<li class="inbox-item" onclick="showMessageModal(${idx})">${msg.subject}</li>`
    ).join('');
}

// Open proposal modal
function showProposal(id) {
    const proposal = proposals.find(p => p.id === id);
    if (!proposal) return;
    currentProposal = proposal;
    // Formatted details
    const d = proposal.details;
    document.getElementById('proposalDetails').innerHTML = `
    <strong>Location:</strong> ${d.location}<br>
    <strong>Date:</strong> ${d.date}<br>
    <strong>Payment:</strong> ${d.payment}<br>
    <strong>Notes:</strong> ${d.notes}
  `;
    document.getElementById('proposalModal').classList.remove('hidden');
    document.getElementById('rejectionArea').style.display = 'none';
    document.getElementById('rejectionReason').value = '';
    document.getElementById('proposalModalButtons').classList.remove('hidden');
    document.getElementById('rejectionButtons').classList.add('hidden');
}

// Close proposal modal
function closeProposalModal() {
    document.getElementById('proposalModal').classList.add('hidden');
}

// Accept proposal
function acceptProposal() {
    if (!currentProposal) return;
    alert(`Proposal accepted: ${currentProposal.title}`);
    proposals = proposals.filter(p => p.id !== currentProposal.id);
    loadProposals();
    closeProposalModal();
}

// Show rejection area
function showRejectionArea() {
    document.getElementById('rejectionArea').style.display = '';
    document.getElementById('proposalModalButtons').classList.add('hidden');
    document.getElementById('rejectionButtons').classList.remove('hidden');
    document.getElementById('rejectionReason').focus();
}

// Cancel rejection
function hideRejectionArea() {
    document.getElementById('rejectionArea').style.display = 'none';
    document.getElementById('proposalModalButtons').classList.remove('hidden');
    document.getElementById('rejectionButtons').classList.add('hidden');
    document.getElementById('rejectionReason').value = '';
}

// Confirm rejection
function confirmRejection() {
    const reason = document.getElementById('rejectionReason').value.trim();
    if (!reason) {
        alert('Please provide a reason for rejection.');
        return;
    }
    alert(`Proposal rejected: ${currentProposal.title}\nReason: ${reason}`);
    proposals = proposals.filter(p => p.id !== currentProposal.id);
    loadProposals();
    closeProposalModal();
}

// Test inbox messages
const inboxMessages = [
    {
        subject: "Welcome! Your account has been activated.",
        body: "Welcome to the platform. Your account is now active and you can start managing your shows and proposals."
    },
    {
        subject: "Your show in Curitiba is confirmed for June 10th.",
        body: "Congratulations! Your show in Curitiba is confirmed for June 10th, 2025. Please check your calendar for details."
    },
    {
        subject: "Payment for the Rio de Janeiro event is pending.",
        body: "Reminder: The payment for your event in Rio de Janeiro scheduled for May 30th, 2025 is still pending. Please complete the payment to confirm."
    },
    {
        subject: "Youfbvdxbfh.",
        body: "Congratulations! Your show in Curitiba is confirmed for June 10th, 2025. Please check your calendar for details."
    },
    {
        subject: "Paymbfsfbfgb Janefbgfgbnding.",
        body: "Reminder: The payment for your event in Rio de Janeiro scheduled for May 30th, 2025 is still pending. Please complete the payment to confirm."
    }
];

// Show message modal
function showMessageModal(idx) {
    const msg = inboxMessages[idx];
    if (!msg) return;
    document.getElementById('messageContent').innerHTML =
        `<strong>${msg.subject}</strong><br><br>${msg.body}`;
    document.getElementById('messageModal').classList.remove('hidden');
}

// Close message modal
function closeMessageModal() {
    document.getElementById('messageModal').classList.add('hidden');
}

// Login with Enter
document.addEventListener('DOMContentLoaded', function () {
    document.getElementById('username').addEventListener('keydown', function (e) {
        if (e.key === 'Enter') login();
    });
    document.getElementById('password').addEventListener('keydown', function (e) {
        if (e.key === 'Enter') login();
    });
    // Close proposal modal when clicking outside content
    document.getElementById('proposalModal').addEventListener('mousedown', function (e) {
        if (e.target === this) closeProposalModal();
    });
    // Prevent login modal submit if not logged in
    document.getElementById('loginModal').addEventListener('mousedown', function (e) {
        if (e.target === this) e.preventDefault();
    });
});