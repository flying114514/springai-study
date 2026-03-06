// 存储当前会话的聊天记录
let currentSessionMessages = [];

// 发送消息函数
async function sendMessage() {
    const queryInput = document.getElementById('query');
    const conversationIdInput = document.getElementById('conversationId');
    const sendBtn = document.getElementById('sendBtn');

    const query = queryInput.value.trim();
    const conversationId = conversationIdInput.value.trim();

    if (!query) {
        alert('请输入消息内容');
        return;
    }

    if (!conversationId) {
        alert('请输入会话ID');
        return;
    }

    // 禁用发送按钮，防止重复发送
    sendBtn.disabled = true;
    sendBtn.textContent = '发送中...';

    try {
        // 添加用户消息到界面
        addMessageToUI(query, 'user', new Date());

        // 发送请求到后端
        const response = await fetch('/custom/memory/chat', {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            },
            // 将参数作为查询参数传递
            body: null
        });

        // 构建带参数的URL
        const url = new URL('/custom/memory/chat', window.location.origin);
        url.searchParams.append('query', query);
        url.searchParams.append('conversationId', conversationId);

        const apiResponse = await fetch(url, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            }
        });

        if (!apiResponse.ok) {
            throw new Error(`API请求失败: ${apiResponse.status}`);
        }

        const aiResponse = await apiResponse.text();

        // 添加AI响应到界面
        addMessageToUI(aiResponse, 'ai', new Date());

        // 清空输入框
        queryInput.value = '';

    } catch (error) {
        console.error('发送消息失败:', error);
        addErrorMessage(`发送消息失败: ${error.message}`);
    } finally {
        // 重新启用发送按钮
        sendBtn.disabled = false;
        sendBtn.textContent = '发送消息';
    }
}

// 添加消息到UI
function addMessageToUI(content, sender, timestamp) {
    const chatHistory = document.getElementById('chatHistory');

    const messageDiv = document.createElement('div');
    messageDiv.className = `message ${sender}-message`;

    const timeString = formatTime(timestamp);

    messageDiv.innerHTML = `
        <div>${content}</div>
        <div class="timestamp">${timeString}</div>
    `;

    chatHistory.appendChild(messageDiv);

    // 滚动到底部
    chatHistory.scrollTop = chatHistory.scrollHeight;

    // 保存到会话消息数组
    currentSessionMessages.push({
        content: content,
        sender: sender,
        timestamp: timestamp
    });
}

// 添加错误消息
function addErrorMessage(errorMsg) {
    const chatHistory = document.getElementById('chatHistory');

    const errorDiv = document.createElement('div');
    errorDiv.className = 'error-message';
    errorDiv.textContent = errorMsg;

    chatHistory.appendChild(errorDiv);

    // 滚动到底部
    chatHistory.scrollTop = chatHistory.scrollHeight;
}

// 格式化时间
function formatTime(date) {
    return date.toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    });
}

// 支持回车键发送消息
document.getElementById('query').addEventListener('keypress', function(e) {
    if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault();
        sendMessage();
    }
});

// 页面加载完成后的初始化
document.addEventListener('DOMContentLoaded', function() {
    console.log('自定义记忆聊天界面已加载');

    // 添加欢迎消息
    addMessageToUI('您好！欢迎使用自定义记忆聊天系统。我可以记住我们的对话历史。', 'ai', new Date());
});

