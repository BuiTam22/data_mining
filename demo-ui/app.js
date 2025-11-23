// API Base URLs
const COLLECTOR_API = 'http://localhost:8081/api/collector';
const ANALYZER_API = 'http://localhost:8082/api/analyzer';
const RECOMMENDER_API = 'http://localhost:8083/api/recommender';

// Store for random user IDs
let randomUserIds = [];

// Tab switching
function showTab(tabName) {
    // Hide all tabs
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });
    
    // Remove active class from all buttons
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    
    // Show selected tab
    document.getElementById(`${tabName}-tab`).classList.add('active');
    
    // Add active class to clicked button
    event.target.classList.add('active');
    
    // Load dashboard data if dashboard tab is opened
    if (tabName === 'dashboard') {
        loadDashboard();
    }
}

// Generate Mock Data
async function generateMockData() {
    const numUsers = document.getElementById('numUsers').value;
    const eventsPerUser = document.getElementById('eventsPerUser').value;
    const statusDiv = document.getElementById('mockDataStatus');
    
    statusDiv.className = 'status info';
    statusDiv.textContent = 'Đang tạo dữ liệu mẫu...';
    
    try {
        const response = await fetch(
            `${COLLECTOR_API}/mock/generate?users=${numUsers}&eventsPerUser=${eventsPerUser}`,
            { method: 'POST' }
        );
        
        if (response.ok) {
            const message = await response.text();
            statusDiv.className = 'status success';
            statusDiv.textContent = `✅ ${message}`;
            
            // Clear stored user IDs to fetch new ones
            randomUserIds = [];
        } else {
            throw new Error('Failed to generate mock data');
        }
    } catch (error) {
        statusDiv.className = 'status error';
        statusDiv.textContent = `❌ Lỗi: ${error.message}`;
    }
}

// Get User Events
async function getUserEvents() {
    const userId = document.getElementById('userIdEvents').value;
    const resultDiv = document.getElementById('eventsResult');
    
    if (!userId) {
        resultDiv.innerHTML = '<div class="status error">Vui lòng nhập User ID</div>';
        return;
    }
    
    resultDiv.innerHTML = '<div class="loading">Đang tải dữ liệu</div>';
    
    try {
        const response = await fetch(`${COLLECTOR_API}/users/${userId}/events`);
        const events = await response.json();
        
        if (events.length === 0) {
            resultDiv.innerHTML = '<div class="status info">Không có events nào cho user này</div>';
            return;
        }
        
        let html = `<h3>Tìm thấy ${events.length} events:</h3>`;
        html += '<table class="table"><thead><tr><th>ID</th><th>Problem ID</th><th>Event Type</th><th>Timestamp</th><th>Metadata</th></tr></thead><tbody>';
        
        events.forEach(event => {
            html += `<tr>
                <td>${event.id.substring(0, 8)}...</td>
                <td>${event.problemId ? event.problemId.substring(0, 8) + '...' : 'N/A'}</td>
                <td>${event.eventType}</td>
                <td>${new Date(event.timestamp).toLocaleString('vi-VN')}</td>
                <td>${event.metadata || 'N/A'}</td>
            </tr>`;
        });
        
        html += '</tbody></table>';
        resultDiv.innerHTML = html;
    } catch (error) {
        resultDiv.innerHTML = `<div class="status error">❌ Lỗi: ${error.message}</div>`;
    }
}

// Get User Activities
async function getUserActivities() {
    const userId = document.getElementById('userIdActivities').value;
    const resultDiv = document.getElementById('activitiesResult');
    
    if (!userId) {
        resultDiv.innerHTML = '<div class="status error">Vui lòng nhập User ID</div>';
        return;
    }
    
    resultDiv.innerHTML = '<div class="loading">Đang tải dữ liệu</div>';
    
    try {
        const response = await fetch(`${COLLECTOR_API}/users/${userId}/activities`);
        const activities = await response.json();
        
        if (activities.length === 0) {
            resultDiv.innerHTML = '<div class="status info">Không có activities nào cho user này</div>';
            return;
        }
        
        let html = `<h3>Tìm thấy ${activities.length} activities:</h3>`;
        html += '<table class="table"><thead><tr><th>ID</th><th>Action</th><th>Target ID</th><th>Timestamp</th><th>Metadata</th></tr></thead><tbody>';
        
        activities.forEach(activity => {
            html += `<tr>
                <td>${activity.id.substring(0, 8)}...</td>
                <td>${activity.action}</td>
                <td>${activity.targetId ? activity.targetId.substring(0, 8) + '...' : 'N/A'}</td>
                <td>${new Date(activity.timestamp).toLocaleString('vi-VN')}</td>
                <td>${activity.metadata ? JSON.stringify(activity.metadata).substring(0, 50) + '...' : 'N/A'}</td>
            </tr>`;
        });
        
        html += '</tbody></table>';
        resultDiv.innerHTML = html;
    } catch (error) {
        resultDiv.innerHTML = `<div class="status error">❌ Lỗi: ${error.message}</div>`;
    }
}

// Analyze User
async function analyzeUser() {
    const userId = document.getElementById('userIdAnalyze').value;
    const statusDiv = document.getElementById('analyzeStatus');
    
    if (!userId) {
        statusDiv.className = 'status error';
        statusDiv.textContent = 'Vui lòng nhập User ID';
        return;
    }
    
    statusDiv.className = 'status info';
    statusDiv.textContent = 'Đang phân tích user...';
    
    try {
        const response = await fetch(`${ANALYZER_API}/users/${userId}/analyze`, {
            method: 'POST'
        });
        
        if (response.ok) {
            const message = await response.text();
            statusDiv.className = 'status success';
            statusDiv.textContent = `✅ ${message}`;
        } else {
            throw new Error('Failed to analyze user');
        }
    } catch (error) {
        statusDiv.className = 'status error';
        statusDiv.textContent = `❌ Lỗi: ${error.message}`;
    }
}

// Get User Summary
async function getUserSummary() {
    const userId = document.getElementById('userIdSummary').value;
    const resultDiv = document.getElementById('summaryResult');
    
    if (!userId) {
        resultDiv.innerHTML = '<div class="status error">Vui lòng nhập User ID</div>';
        return;
    }
    
    resultDiv.innerHTML = '<div class="loading">Đang tải dữ liệu</div>';
    
    try {
        const response = await fetch(`${ANALYZER_API}/users/${userId}/summary`);
        
        if (response.status === 404) {
            resultDiv.innerHTML = '<div class="status info">Chưa có summary cho user này. Hãy chạy phân tích trước.</div>';
            return;
        }
        
        const summary = await response.json();
        
        let html = '<h3>📊 User Summary:</h3>';
        html += '<div class="stats-grid">';
        html += `<div class="stat-card">
            <div class="stat-value">${summary.totalSubmission || 0}</div>
            <div class="stat-label">Tổng submissions</div>
        </div>`;
        html += `<div class="stat-card">
            <div class="stat-value">${summary.acceptedSubmission || 0}</div>
            <div class="stat-label">Accepted</div>
        </div>`;
        html += `<div class="stat-card">
            <div class="stat-value">${((summary.successRate || 0) * 100).toFixed(1)}%</div>
            <div class="stat-label">Tỷ lệ thành công</div>
        </div>`;
        html += `<div class="stat-card">
            <div class="stat-value">${summary.favoriteLang || 'N/A'}</div>
            <div class="stat-label">Ngôn ngữ yêu thích</div>
        </div>`;
        html += '</div>';
        
        html += `<div style="margin-top: 20px; padding: 15px; background: white; border-radius: 8px;">
            <p><strong>Skill Level:</strong> ${summary.skillLevel || 'N/A'}</p>
            <p><strong>Last Active:</strong> ${summary.lastActive ? new Date(summary.lastActive).toLocaleString('vi-VN') : 'N/A'}</p>
            <p><strong>Updated At:</strong> ${summary.updatedAt ? new Date(summary.updatedAt).toLocaleString('vi-VN') : 'N/A'}</p>
        </div>`;
        
        resultDiv.innerHTML = html;
    } catch (error) {
        resultDiv.innerHTML = `<div class="status error">❌ Lỗi: ${error.message}</div>`;
    }
}

// Analyze Problem
async function analyzeProblem() {
    const problemId = document.getElementById('problemIdAnalyze').value;
    const statusDiv = document.getElementById('problemAnalyzeStatus');
    
    if (!problemId) {
        statusDiv.className = 'status error';
        statusDiv.textContent = 'Vui lòng nhập Problem ID';
        return;
    }
    
    statusDiv.className = 'status info';
    statusDiv.textContent = 'Đang phân tích problem...';
    
    try {
        const response = await fetch(`${ANALYZER_API}/problems/${problemId}/analyze`, {
            method: 'POST'
        });
        
        if (response.ok) {
            const message = await response.text();
            statusDiv.className = 'status success';
            statusDiv.textContent = `✅ ${message}`;
        } else {
            throw new Error('Failed to analyze problem');
        }
    } catch (error) {
        statusDiv.className = 'status error';
        statusDiv.textContent = `❌ Lỗi: ${error.message}`;
    }
}

// Run Daily Analysis
async function runDailyAnalysis() {
    const statusDiv = document.getElementById('dailyAnalysisStatus');
    
    statusDiv.className = 'status info';
    statusDiv.textContent = 'Đang chạy daily analysis job...';
    
    try {
        const response = await fetch(`${ANALYZER_API}/jobs/daily`, {
            method: 'POST'
        });
        
        if (response.ok) {
            const message = await response.text();
            statusDiv.className = 'status success';
            statusDiv.textContent = `✅ ${message}`;
        } else {
            throw new Error('Failed to run daily analysis');
        }
    } catch (error) {
        statusDiv.className = 'status error';
        statusDiv.textContent = `❌ Lỗi: ${error.message}`;
    }
}

// Get Recommendations
async function getRecommendations() {
    const userId = document.getElementById('userIdRecommend').value;
    const limit = document.getElementById('recommendLimit').value;
    const resultDiv = document.getElementById('recommendationsResult');
    
    if (!userId) {
        resultDiv.innerHTML = '<div class="status error">Vui lòng nhập User ID</div>';
        return;
    }
    
    resultDiv.innerHTML = '<div class="loading">Đang tải recommendations</div>';
    
    try {
        const response = await fetch(`${RECOMMENDER_API}/users/${userId}/recommendations?limit=${limit}`);
        const recommendations = await response.json();
        
        if (recommendations.length === 0) {
            resultDiv.innerHTML = '<div class="status info">Không có recommendations nào cho user này</div>';
            return;
        }
        
        let html = `<h3>💡 ${recommendations.length} Recommendations:</h3>`;
        
        recommendations.forEach((rec, index) => {
            html += `<div class="recommendation-item">
                <h4>#${index + 1} - Problem ID: ${rec.problemId.substring(0, 8)}...</h4>
                <p><strong>Algorithm:</strong> ${rec.algorithm || 'N/A'}</p>
                <span class="score">Score: ${(rec.score * 100).toFixed(2)}%</span>
            </div>`;
        });
        
        resultDiv.innerHTML = html;
    } catch (error) {
        resultDiv.innerHTML = `<div class="status error">❌ Lỗi: ${error.message}</div>`;
    }
}

// Submit Feedback
async function submitFeedback() {
    const userId = document.getElementById('feedbackUserId').value;
    const recommendationId = document.getElementById('feedbackRecId').value;
    const isHelpful = document.getElementById('feedbackHelpful').value === 'true';
    const comment = document.getElementById('feedbackComment').value;
    const statusDiv = document.getElementById('feedbackStatus');
    
    if (!userId || !recommendationId) {
        statusDiv.className = 'status error';
        statusDiv.textContent = 'Vui lòng nhập đầy đủ thông tin';
        return;
    }
    
    statusDiv.className = 'status info';
    statusDiv.textContent = 'Đang gửi feedback...';
    
    try {
        const params = new URLSearchParams({
            userId: userId,
            recommendationId: recommendationId,
            isHelpful: isHelpful,
            ...(comment && { comment: comment })
        });
        
        const response = await fetch(`${RECOMMENDER_API}/feedback?${params}`, {
            method: 'POST'
        });
        
        if (response.ok) {
            const message = await response.text();
            statusDiv.className = 'status success';
            statusDiv.textContent = `✅ ${message}`;
            
            // Clear form
            document.getElementById('feedbackUserId').value = '';
            document.getElementById('feedbackRecId').value = '';
            document.getElementById('feedbackComment').value = '';
        } else {
            throw new Error('Failed to submit feedback');
        }
    } catch (error) {
        statusDiv.className = 'status error';
        statusDiv.textContent = `❌ Lỗi: ${error.message}`;
    }
}

// Get Random User ID
async function getRandomUserId(inputId) {
    // Try to get user IDs from events
    if (randomUserIds.length === 0) {
        try {
            // Generate some mock data first if needed, or try to get from a sample
            // For now, we'll generate a UUID or try to fetch from existing data
            const response = await fetch(`${COLLECTOR_API}/mock/generate?users=1&eventsPerUser=1`, {
                method: 'POST'
            });
            
            // After generating, we need to get actual user IDs
            // Since we don't have an endpoint to list users, we'll use a placeholder
            // In a real scenario, you'd have an endpoint to list users
        } catch (error) {
            console.error('Error generating sample data:', error);
        }
    }
    
    // For demo purposes, generate a random UUID format
    const uuid = 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
        const r = Math.random() * 16 | 0;
        const v = c === 'x' ? r : (r & 0x3 | 0x8);
        return v.toString(16);
    });
    
    document.getElementById(inputId).value = uuid;
}

// Load Dashboard
async function loadDashboard() {
    // This is a simplified dashboard
    // In a real scenario, you'd have endpoints to get aggregated statistics
    
    document.getElementById('totalUsers').textContent = 'N/A';
    document.getElementById('totalEvents').textContent = 'N/A';
    document.getElementById('totalProblems').textContent = 'N/A';
    document.getElementById('avgSuccessRate').textContent = 'N/A';
    
    // Try to get some sample data for visualization
    try {
        // This would require additional endpoints
        // For now, we'll show a message
        document.getElementById('topUsersList').innerHTML = 
            '<div class="status info">Dashboard đang được phát triển. Cần thêm API endpoints để lấy thống kê tổng hợp.</div>';
    } catch (error) {
        console.error('Error loading dashboard:', error);
    }
    
    // Create a sample chart
    const ctx = document.getElementById('eventsChart');
    if (ctx) {
        new Chart(ctx, {
            type: 'line',
            data: {
                labels: ['Thứ 2', 'Thứ 3', 'Thứ 4', 'Thứ 5', 'Thứ 6', 'Thứ 7', 'CN'],
                datasets: [{
                    label: 'Số lượng Events',
                    data: [12, 19, 15, 25, 22, 18, 14],
                    borderColor: '#667eea',
                    backgroundColor: 'rgba(102, 126, 234, 0.1)',
                    tension: 0.4
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        display: true,
                        position: 'top'
                    }
                }
            }
        });
    }
}

// Initialize
document.addEventListener('DOMContentLoaded', function() {
    console.log('Demo UI initialized');
});

