// =======================
// --- Global Variables ---
// =======================
let stompClient = null;
let currentUsername = null;
let jwtToken = null;
let currentChatId = null;
let currentChatSubscription = null;

// =======================
// --- DOM Elements ---
// =======================
const authPage = document.querySelector('#auth-page');
const chatPage = document.querySelector('#chat-page');
const loginForm = document.querySelector('#loginForm');
const registerForm = document.querySelector('#registerForm');
const messageInput = document.querySelector('#message');
const messageArea = document.querySelector('#messageArea');
const chatTitle = document.querySelector('#chatTitle');
const chatList = document.querySelector('#chatList');
const sendButton = document.querySelector('#sendMessage');


// =======================
// --- Authentication ---
// =======================

loginForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const username = document.querySelector('#loginUsername').value;
    const password = document.querySelector('#loginPassword').value;
    authenticate(username, password);
});

registerForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const username = document.querySelector('#registerUsername').value;
    const password = document.querySelector('#registerPassword').value;
    register(username, password);
});

async function authenticate(username, password) {
    try {
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password }),
        });

        const data = await response.json();
        //console.log("🧾 Full login response:", data);
        console.log("🧾 Full backend login response:", data);
        console.log("🧾 Response keys from backend:", Object.keys(data));


        if (!response.ok) throw new Error(data.message || 'Login failed');

        // 🧠 Get token safely
        const token = data.accessToken || data.token || data.jwt;
        if (!token || typeof token !== 'string' || !token.includes('.')) {
            console.error("❌ Invalid token received:", token);
            displayError('Invalid token received. Check backend.');
            return;
        }

        // ✅ Save to memory + storage
        jwtToken = token;
        localStorage.setItem('jwtToken', token);
        localStorage.setItem('currentUsername', username);

        // Double-check
        const saved = localStorage.getItem('jwtToken');
        console.log("💾 Saved token:", saved);

        if (!saved || saved === 'undefined') {
            console.error("⚠️ Token not saved properly!");
            return;
        }

        // ✅ Continue after short delay
        showChatPage();
        setTimeout(() => {
            jwtToken = localStorage.getItem('jwtToken');
            console.log("🚀 Proceeding with verified token:", jwtToken);
            connectToWebSocket();
            loadChats();
        }, 300);
    } catch (error) {
        console.error("❌ Authentication error:", error);
        displayError(error.message || 'Login failed');
    }
}


function register(username, password) {
    fetch('/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
    })
        .then((response) => {
            if (!response.ok) throw new Error('Registration failed');
            return response.json();
        })
        .then(() => {
            alert('Registration successful! Please login now.');
        })
        .catch((error) => {
            console.error('❌ Registration error:', error);
            displayError('Registration failed');
        });
}


// =======================
// --- Page Switching ---
// =======================

function showChatPage() {
    authPage.classList.add('hidden');
    chatPage.classList.remove('hidden');
}


// =======================
// --- WebSocket Logic ---
// =======================

function connectToWebSocket() {
    const tokenToUse = jwtToken || localStorage.getItem('jwtToken');
    if (!tokenToUse) {
        console.error('❌ No JWT token found for WebSocket connection');
        return;
    }

    console.log('🔗 Connecting to WebSocket with token:', tokenToUse);
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);

    stompClient.connect(
        { Authorization: `Bearer ${tokenToUse}` },
        onConnected,
        onError
    );
}

function onConnected() {
    console.log('✅ Connected to WebSocket Server');
    loadChats();
}

function onError(error) {
    console.error('❌ WebSocket connection error:', error);
    displayError('WebSocket connection failed. Please re-login.');

    if (error && error.headers && error.headers.message?.includes('Unauthorized')) {
        localStorage.clear();
        location.reload();
    }
}


// =======================
// --- Chat Management ---
// =======================
async function loadChats() {
    const token = jwtToken || localStorage.getItem('jwtToken');
    const privateChatList = document.querySelector('#private-chat-list');
    privateChatList.innerHTML = '<li class="p-3 text-sm text-gray-500 text-center">Loading chats...</li>';

    try {
        const response = await fetch('http://localhost:8080/api/chats', {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        });

        console.log("📨 Chat fetch status:", response.status);

        if (!response.ok) {
            const text = await response.text();
            console.error("❌ Error fetching chats:", text);
            privateChatList.innerHTML = `<li class="p-3 text-sm text-red-500 text-center">Error (${response.status}) loading chats.</li>`;
            return;
        }

        const chats = await response.json();
        console.log("💬 Chats fetched:", chats);
        console.log("✅ Type of chats:", typeof chats);

        // ✅ Strong defensive checks
        if (!chats) {
            console.error("🚫 Chats is null or undefined");
            privateChatList.innerHTML = '<li class="p-3 text-sm text-red-500 text-center">No chats returned from server.</li>';
            return;
        }

        if (!Array.isArray(chats)) {
            console.error("🚫 Expected array, got:", chats);
            privateChatList.innerHTML = '<li class="p-3 text-sm text-red-500 text-center">Invalid response format.</li>';
            return;
        }

        if (chats.length === 0) {
            console.warn("⚠️ No chats found");
            privateChatList.innerHTML = '<li class="p-3 text-sm text-gray-500 text-center">No chats available.</li>';
            return;
        }

        console.log("✅ Calling renderChatList with:", chats);
        renderChatList(chats);

    } catch (err) {
        console.error("⚠️ Network error:", err);
        privateChatList.innerHTML = '<li class="p-3 text-sm text-gray-500 text-center">Connection issue. Try refreshing.</li>';
    }
}



//
function renderChatList(chats) {
    const privateChatList = document.querySelector('#private-chat-list');
    const groupChatList = document.querySelector('#group-chat-list');

    privateChatList.innerHTML = '';
    groupChatList.innerHTML = '';

    console.log("🧾 renderChatList() input:", chats);

    // ✅ Defensive checks
    if (!chats) {
        console.error("🚫 renderChatList() received null or undefined");
        privateChatList.innerHTML =
            '<li class="p-3 text-sm text-red-500 text-center">No chats data received.</li>';
        return;
    }

    if (!Array.isArray(chats)) {
        console.error("🚫 renderChatList() expected an array but got:", typeof chats, chats);
        privateChatList.innerHTML =
            '<li class="p-3 text-sm text-red-500 text-center">Invalid chat data format.</li>';
        return;
    }

    if (chats.length === 0) {
        console.warn("⚠️ renderChatList() received empty array");
        privateChatList.innerHTML =
            '<li class="p-3 text-sm text-gray-500 text-center">No chats available.</li>';
        return;
    }

    console.log("✅ Valid chats array:", chats);

    // ✅ Render each chat
    chats.forEach((chat, i) => {
        if (!chat || typeof chat !== 'object') {
            console.warn(`⚠️ Skipping invalid chat at index ${i}:`, chat);
            return;
        }

        console.log(`💬 Rendering chat [${i}]:`, chat);

        const li = document.createElement('li');
        li.classList.add(
            'chat-item', 'p-3', 'bg-white', 'rounded-lg', 'shadow-sm',
            'hover:bg-blue-100', 'cursor-pointer', 'transition', 'duration-100',
            'flex', 'justify-between', 'items-center'
        );

        const chatName = chat.roomName || 'Unnamed Chat';
        li.innerHTML = `<span class="font-medium text-gray-800">${chatName}</span>`;
        li.dataset.chatId = chat.id || '';
        li.dataset.chatType = chat.group ? 'GROUP' : 'PRIVATE';

        li.addEventListener('click', () => {
            console.log(`💬 Opening chat: ${chatName} (ID: ${chat.id})`);
            openChat(chat.id, chatName);
        });

        if (chat.group) groupChatList.appendChild(li);
        else privateChatList.appendChild(li);
    });

    // ✅ Add fallbacks
    if (privateChatList.children.length === 0)
        privateChatList.innerHTML =
            '<li class="p-3 text-sm text-gray-500 text-center">No private chats.</li>';

    if (groupChatList.children.length === 0)
        groupChatList.innerHTML =
            '<li class="p-3 text-sm text-gray-500 text-center">No group chats.</li>';

    console.log("✅ renderChatList() finished successfully");
}



//

function openChat(chatId, chatName) {
    console.log(`💬 Opening chat: ${chatName} (ID: ${chatId})`);

    chatTitle.textContent = chatName;
    currentChatId = chatId;
    messageArea.innerHTML = '';

    if (currentChatSubscription) {
        currentChatSubscription.unsubscribe();
    }

    currentChatSubscription = stompClient.subscribe(
        `/topic/messages/${chatId}`,
        onMessageReceived
    );

    loadChatMessages(chatId);
}

//

function loadChatMessages(chatId) {
    const tokenToUse = jwtToken || localStorage.getItem('jwtToken');
    if (!tokenToUse) return;

    fetch(`/api/chats/${chatId}/messages`, {
        method: 'GET',
        headers: { Authorization: `Bearer ${tokenToUse}` },
    })
        .then((response) => {
            if (!response.ok) throw new Error('Failed to load messages');
            return response.json();
        })
        .then((messages) => {
            messageArea.innerHTML = '';
            messages.forEach(displayMessage);
        })
        .catch((error) => {
            console.error('❌ Error loading messages:', error);
        });
}




// =======================
// --- Sending Messages ---
// =======================

sendButton.addEventListener('click', sendMessage);

function sendMessage() {
    const messageContent = messageInput.value.trim();
    if (messageContent && stompClient && currentChatId) {
        const chatMessage = {
            sender: currentUsername,
            content: messageContent,
            chatId: currentChatId,
        };
        stompClient.send(`/app/chat.sendMessage/${currentChatId}`, {}, JSON.stringify(chatMessage));
        messageInput.value = '';
    } else {
        console.warn('⚠️ Message not sent - missing content or connection');
    }
}

function onMessageReceived(payload) {
    const message = JSON.parse(payload.body);
    displayMessage(message);
}

function displayMessage(message) {
    const messageElement = document.createElement('div');
    messageElement.classList.add('message');
    messageElement.classList.add(message.sender === currentUsername ? 'sent' : 'received');
    messageElement.textContent = `${message.sender}: ${message.content}`;
    messageArea.appendChild(messageElement);
    messageArea.scrollTop = messageArea.scrollHeight;
}


// =======================
// --- Helper ---
// =======================

function displayError(message) {
    const chatList = document.getElementById('chatList');
    chatList.innerHTML = `<p style="color:red;">${message}</p>`;
}

function clearError() {
    const chatList = document.getElementById('chatList');
    chatList.innerHTML = ''; // Clears error message when successful
}





// =======================
// --- Auto-login if token exists ---
// =======================

document.addEventListener('DOMContentLoaded', () => {
    const savedToken = localStorage.getItem('jwtToken');
    const savedUsername = localStorage.getItem('currentUsername');

    if (savedToken && savedToken !== 'undefined' && savedUsername) {
        console.log('🔐 Auto-login with saved token');
        jwtToken = savedToken;
        currentUsername = savedUsername;
        showChatPage();
        setTimeout(() => {
            connectToWebSocket();
            loadChats();
        }, 300);
    }
});
