// API Configuration
const API_BASE_URL = window.location.origin;

// DOM Elements
const micButton = document.getElementById('micButton');
const micText = document.getElementById('micText');
const textInput = document.getElementById('textInput');
const sendButton = document.getElementById('sendButton');
const chatContainer = document.getElementById('chatContainer');
const statusText = document.getElementById('statusText');
const intentValue = document.getElementById('intentValue');
const latencyValue = document.getElementById('latencyValue');
const sourceValue = document.getElementById('sourceValue');

// Speech Recognition
let recognition = null;
let synthesis = window.speechSynthesis;
let isListening = false;
let currentUtterance = null;

// Initialize Speech Recognition
if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    recognition = new SpeechRecognition();
    recognition.continuous = false;
    recognition.interimResults = false;
    recognition.lang = 'en-US';

    recognition.onstart = () => {
        isListening = true;
        micButton.classList.add('listening');
        micText.textContent = 'Listening...';
        statusText.textContent = 'Listening to your question...';
    };

    recognition.onresult = (event) => {
        const transcript = event.results[0][0].transcript;
        console.log('Recognized:', transcript);
        addMessage(transcript, 'user');
        processQuery(transcript);
    };

    recognition.onerror = (event) => {
        console.error('Speech recognition error:', event.error);
        statusText.textContent = 'Error: ' + event.error;
        resetMicButton();
    };

    recognition.onend = () => {
        resetMicButton();
    };
} else {
    micButton.disabled = true;
    micText.textContent = 'Voice not supported';
    console.error('Speech recognition not supported');
}

// Event Listeners
micButton.addEventListener('click', () => {
    if (!recognition) {
        alert('Speech recognition is not supported in your browser. Please use Chrome or Edge.');
        return;
    }

    if (isListening) {
        recognition.stop();
        stopSpeaking();
    } else {
        // Stop any ongoing speech before starting recognition
        stopSpeaking();
        recognition.start();
    }
});

sendButton.addEventListener('click', () => {
    const query = textInput.value.trim();
    if (query) {
        addMessage(query, 'user');
        processQuery(query);
        textInput.value = '';
    }
});

textInput.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') {
        sendButton.click();
    }
});

// Functions
function resetMicButton() {
    isListening = false;
    micButton.classList.remove('listening');
    micText.textContent = 'Click to Speak';
    statusText.textContent = 'Ready to assist';
}

function addMessage(text, sender) {
    // Remove welcome message if present
    const welcomeMessage = chatContainer.querySelector('.welcome-message');
    if (welcomeMessage) {
        welcomeMessage.remove();
    }

    const messageDiv = document.createElement('div');
    messageDiv.className = `message ${sender}`;
    messageDiv.textContent = text;
    chatContainer.appendChild(messageDiv);
    chatContainer.scrollTop = chatContainer.scrollHeight;
}

function addAssistantMessage(text, citation) {
    const welcomeMessage = chatContainer.querySelector('.welcome-message');
    if (welcomeMessage) {
        welcomeMessage.remove();
    }

    const messageDiv = document.createElement('div');
    messageDiv.className = 'message assistant';
    messageDiv.innerHTML = `
        ${text}
        ${citation ? `<div class="message-citation">${citation}</div>` : ''}
    `;
    chatContainer.appendChild(messageDiv);
    chatContainer.scrollTop = chatContainer.scrollHeight;
}

async function processQuery(query) {
    statusText.textContent = 'Processing your request...';
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/query`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ query: query })
        });

        if (!response.ok) {
            throw new Error('Failed to process query');
        }

        const data = await response.json();
        
        // Update UI
        addAssistantMessage(data.answer, data.citation);
        intentValue.textContent = data.intent || '-';
        latencyValue.textContent = data.latencyMs ? `${data.latencyMs}ms` : '-';
        sourceValue.textContent = data.sources && data.sources.length > 0 ? data.sources[0] : '-';
        
        // Speak the response
        speak(data.answer);
        
        statusText.textContent = 'Ready to assist';
    } catch (error) {
        console.error('Error processing query:', error);
        addAssistantMessage('Sorry, I encountered an error processing your request. Please try again.', null);
        statusText.textContent = 'Error occurred';
    }
}

function speak(text) {
    // Stop any ongoing speech
    stopSpeaking();

    currentUtterance = new SpeechSynthesisUtterance(text);
    currentUtterance.rate = 1.0;
    currentUtterance.pitch = 1.0;
    currentUtterance.volume = 1.0;

    currentUtterance.onstart = () => {
        statusText.textContent = 'Speaking response...';
    };

    currentUtterance.onend = () => {
        statusText.textContent = 'Ready to assist';
        currentUtterance = null;
    };

    currentUtterance.onerror = (event) => {
        console.error('Speech synthesis error:', event);
        statusText.textContent = 'Ready to assist';
        currentUtterance = null;
    };

    synthesis.speak(currentUtterance);
}

function stopSpeaking() {
    if (synthesis.speaking) {
        synthesis.cancel();
    }
    currentUtterance = null;
}

// Check backend health on load
fetch(`${API_BASE_URL}/api/health`)
    .then(response => response.text())
    .then(data => {
        console.log('Backend health:', data);
    })
    .catch(error => {
        console.error('Backend not reachable:', error);
        statusText.textContent = 'Backend not connected';
    });

