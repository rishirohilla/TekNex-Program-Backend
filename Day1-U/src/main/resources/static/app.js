const API_BASE = '/api/dealers';

function getDealerId() {
    return document.getElementById('dealerId').value || 'dealer-001';
}

function showMessage(text, isError = false) {
    const msg = document.getElementById('message');
    msg.textContent = text;
    msg.className = `message ${isError ? 'message-error' : 'message-success'}`;
    setTimeout(() => msg.className = 'message hidden', 3000);
}

async function loadLeads() {
    const dealerId = getDealerId();
    try {
        const response = await fetch(`${API_BASE}/${dealerId}/leads`);
        const leads = await response.json();
        renderLeads(leads);
    } catch (error) {
        document.getElementById('leadList').innerHTML = '<p>Error loading leads</p>';
    }
}

function renderLeads(leads) {
    const container = document.getElementById('leadList');
    if (!leads.length) {
        container.innerHTML = '<p>No leads found. Create one!</p>';
        return;
    }
    container.innerHTML = leads.map(lead => `
        <div class="lead-item">
            <div class="lead-header">
                <span class="lead-name">${lead.firstName} ${lead.lastName}</span>
                <span class="lead-state state-${lead.state}">${lead.state}</span>
            </div>
            <div class="lead-details">
                <div>📧 ${lead.email || 'N/A'} | 📱 ${lead.phone || 'N/A'}</div>
                <div>🚗 ${lead.vehicleInterest || 'No vehicle interest'}</div>
                <div>📊 Source: ${lead.source} | Engagement: ${lead.engagementScore}%</div>
            </div>
            <div class="lead-actions">
                ${getTransitionButtons(lead)}
                <button class="btn btn-secondary btn-sm" onclick="scoreLead('${lead.leadId}')">📈 Score</button>
                <button class="btn btn-secondary btn-sm" onclick="notifyLead('${lead.leadId}')">📧 Notify</button>
                <button class="btn btn-secondary btn-sm" onclick="deleteLead('${lead.leadId}')">🗑️ Delete</button>
            </div>
        </div>
    `).join('');
}

function getTransitionButtons(lead) {
    const transitions = {
        'NEW': ['CONTACTED', 'LOST'],
        'CONTACTED': ['QUALIFIED', 'LOST'],
        'QUALIFIED': ['CONVERTED', 'LOST'],
        'CONVERTED': [],
        'LOST': []
    };
    return (transitions[lead.state] || []).map(state => 
        `<button class="btn btn-primary btn-sm" onclick="transitionLead('${lead.leadId}', '${state}')">${state}</button>`
    ).join('');
}

async function transitionLead(leadId, newState) {
    const dealerId = getDealerId();
    try {
        const response = await fetch(`${API_BASE}/${dealerId}/leads/${leadId}/transition`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ newState })
        });
        if (response.ok) {
            showMessage(`Lead transitioned to ${newState}`);
            loadLeads();
        } else {
            const error = await response.json();
            showMessage(error.error || 'Transition failed', true);
        }
    } catch (error) {
        showMessage('Error transitioning lead', true);
    }
}

async function scoreLead(leadId) {
    const dealerId = getDealerId();
    try {
        const response = await fetch(`${API_BASE}/${dealerId}/leads/${leadId}/score`);
        const result = await response.json();
        alert(`Lead Score: ${result.totalScore}\nCategory: ${result.category}\n\nBreakdown:\n${
            result.breakdown.map(b => `${b.ruleName}: ${b.contribution.toFixed(1)}`).join('\n')
        }`);
    } catch (error) {
        showMessage('Error scoring lead', true);
    }
}

async function notifyLead(leadId) {
    const message = prompt('Enter notification message:');
    if (!message) return;
    const dealerId = getDealerId();
    try {
        const response = await fetch(`${API_BASE}/${dealerId}/leads/${leadId}/notify`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ message, type: 'EMAIL' })
        });
        if (response.ok) {
            showMessage('Notification sent successfully');
        } else {
            showMessage('Failed to send notification', true);
        }
    } catch (error) {
        showMessage('Error sending notification', true);
    }
}

async function deleteLead(leadId) {
    if (!confirm('Delete this lead?')) return;
    const dealerId = getDealerId();
    try {
        await fetch(`${API_BASE}/${dealerId}/leads/${leadId}`, { method: 'DELETE' });
        showMessage('Lead deleted');
        loadLeads();
    } catch (error) {
        showMessage('Error deleting lead', true);
    }
}

document.getElementById('createLeadForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const dealerId = getDealerId();
    const data = {
        tenantId: dealerId,
        siteId: 'site-001',
        firstName: document.getElementById('firstName').value,
        lastName: document.getElementById('lastName').value,
        email: document.getElementById('email').value,
        phoneCountryCode: document.getElementById('phoneCode').value,
        phoneNumber: document.getElementById('phoneNumber').value,
        source: document.getElementById('source').value,
        vehicleMake: document.getElementById('vehicleMake').value || null,
        vehicleModel: document.getElementById('vehicleModel').value || null,
        vehicleYear: parseInt(document.getElementById('vehicleYear').value) || null,
        tradeInValue: parseFloat(document.getElementById('tradeInValue').value) || null,
        engagementScore: parseInt(document.getElementById('engagementScore').value) || 50,
        preferredChannel: 'EMAIL'
    };
    try {
        const response = await fetch(`${API_BASE}/${dealerId}/leads`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        if (response.ok) {
            showMessage('Lead created successfully!');
            e.target.reset();
            document.getElementById('engagementScore').value = '50';
            document.getElementById('phoneCode').value = '+1';
            loadLeads();
        } else {
            const error = await response.json();
            showMessage(error.error || 'Failed to create lead', true);
        }
    } catch (error) {
        showMessage('Error creating lead', true);
    }
});

document.getElementById('dealerId').addEventListener('change', loadLeads);
loadLeads();

