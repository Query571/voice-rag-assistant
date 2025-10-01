# 🎬 Demo Video Script

Use this script to record your 2-3 minute demo video.

## 🎥 Recording Setup

- **Tool**: OBS Studio, Loom, or QuickTime
- **Resolution**: 1920x1080 or 1280x720
- **Duration**: 2-3 minutes
- **Audio**: Clear microphone for voice demo

## 📝 Script

### Introduction (15 seconds)

"Hello! I'm going to demonstrate my Voice RAG Customer Care Assistant built with Java Spring Boot. This application uses Retrieval-Augmented Generation to answer customer questions using both voice and text."

### Feature Overview (20 seconds)

**[Show the main interface]**

"The interface features:
- Voice input/output using Web Speech API
- Real-time intent detection
- Multiple customer service flows
- Performance metrics tracking"

### Demo 1: Returns Query (30 seconds)

**[Click microphone button]**

"Let me show you how it works. I'll click the microphone..."

**[Speak clearly]**: "What is your return policy?"

**[Wait for response]**

"As you can see, the assistant:
- Recognized my speech
- Retrieved relevant information from the FAQ knowledge base
- Provided a spoken answer with a citation showing it came from the Returns Policy document
- All in under 2 seconds"

### Demo 2: Order Status (30 seconds)

**[Click microphone again]**

**[Speak]**: "Where is my order number 12345?"

**[Wait for response]**

"Notice how it detected this as an ORDER_STATUS intent and queried our mock order tracking API. It provided the status, current location, and estimated delivery date."

### Demo 3: Billing Query (25 seconds)

**[Use text input this time]**

**[Type]**: "What payment methods do you accept?"

**[Click Send]**

"The system also works with text input. It retrieved information from the Billing FAQ and cited the appropriate source."

### Technical Highlights (30 seconds)

**[Point to metrics panel]**

"The system provides real-time metrics:
- Intent classification (RETURNS, ORDER_STATUS, BILLING, FAQ)
- Response latency (typically 1-2 seconds)
- Source citation for transparency

The architecture includes:
- OpenAI for embeddings and language generation
- Vector-based semantic search
- Spring Boot REST API backend
- Modern responsive frontend"

### Barge-in Demo (20 seconds)

**[Click microphone]**

**[Start speaking, then interrupt the bot]**

"Let me demonstrate the barge-in feature..."

**[Click microphone while bot is speaking]**

"I can interrupt the assistant at any time to ask a new question."

### Closing (10 seconds)

"This complete solution demonstrates:
- Voice I/O with STT and TTS
- RAG pipeline with citations
- Multiple customer intents
- Production-ready architecture

Thank you!"

---

## 🎯 Key Points to Highlight

1. ✅ Voice input working (STT)
2. ✅ Voice output working (TTS)
3. ✅ RAG with source citations
4. ✅ Multiple intents (Returns, Order Status, Billing)
5. ✅ Real-time metrics (latency, intent)
6. ✅ Barge-in capability
7. ✅ Clean, modern UI
8. ✅ Both voice and text input

## 📊 Sample Questions to Demo

**Returns Intent:**
- "What is your return policy?"
- "How do I return an item?"
- "When will I get my refund?"

**Order Status Intent:**
- "Where is my order 12345?"
- "Track my order"
- "What's the status of order 54321?"

**Billing Intent:**
- "What payment methods do you accept?"
- "Why was I charged twice?"
- "Can I get an invoice?"

**General FAQ:**
- "Do you ship internationally?"
- "How long does shipping take?"
- "Do products come with a warranty?"

## 🎨 Visual Tips

- Keep browser at 100% zoom
- Close unnecessary tabs
- Clear chat between demos for clean recording
- Have good lighting
- Minimize background noise
- Speak clearly and at moderate pace

## ✂️ Editing Tips

- Add text overlays for key features
- Highlight the metrics panel when discussing latency
- Circle the citation when it appears
- Add background music (optional, low volume)
- Include title card at start
- Add GitHub repo link at end

---

## 📤 Upload Checklist

- [ ] Video recorded (2-3 minutes)
- [ ] Uploaded to YouTube/Loom
- [ ] Set to Public/Unlisted
- [ ] Added to README.md
- [ ] Included in submission

**Recommended platforms:**
- YouTube (best for public demos)
- Loom (quick and easy)
- Vimeo (professional)

Good luck with your demo! 🎬

