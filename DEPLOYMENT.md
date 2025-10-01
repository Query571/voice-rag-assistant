# 🚀 Deployment Guide

This guide covers deploying the Voice RAG Customer Care Assistant to various platforms.

## 📋 Pre-Deployment Checklist

- [ ] OpenAI API key ready
- [ ] Code tested locally
- [ ] Environment variables configured
- [ ] Build successful: `mvn clean install`
- [ ] Demo video recorded

## 🌐 Deployment Options

### Option 1: Heroku (Recommended for Beginners)

**Pros**: Easy setup, free tier available, automatic SSL
**Cons**: Cold starts on free tier

#### Steps:

1. **Install Heroku CLI**
   ```bash
   # Windows (using Chocolatey)
   choco install heroku-cli

   # macOS
   brew tap heroku/brew && brew install heroku

   # Or download from: https://devcenter.heroku.com/articles/heroku-cli
   ```

2. **Login to Heroku**
   ```bash
   heroku login
   ```

3. **Create Heroku App**
   ```bash
   heroku create voice-rag-assistant
   ```

4. **Set Environment Variables**
   ```bash
   heroku config:set OPENAI_API_KEY=your-openai-api-key
   heroku config:set JAVA_TOOL_OPTIONS="-Xmx512m"
   ```

5. **Create `Procfile`** (in project root):
   ```
   web: java -Dserver.port=$PORT -jar target/voice-rag-assistant-1.0.0.jar
   ```

6. **Create `system.properties`** (in project root):
   ```
   java.runtime.version=17
   ```

7. **Deploy**
   ```bash
   git add .
   git commit -m "Prepare for Heroku deployment"
   git push heroku main
   ```

8. **Open App**
   ```bash
   heroku open
   ```

9. **View Logs**
   ```bash
   heroku logs --tail
   ```

---

### Option 2: Render

**Pros**: Free tier, better performance than Heroku free tier
**Cons**: Requires GitHub repository

#### Steps:

1. **Push to GitHub**
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin https://github.com/yourusername/voice-rag-assistant.git
   git push -u origin main
   ```

2. **Create Render Account**
   - Go to [render.com](https://render.com)
   - Sign up with GitHub

3. **Create New Web Service**
   - Click "New +" → "Web Service"
   - Connect your repository
   - Configure:
     - **Name**: voice-rag-assistant
     - **Environment**: Java
     - **Build Command**: `mvn clean install`
     - **Start Command**: `java -jar target/voice-rag-assistant-1.0.0.jar`

4. **Add Environment Variables**
   - Click "Environment"
   - Add: `OPENAI_API_KEY` = your-key

5. **Deploy**
   - Click "Create Web Service"
   - Wait for deployment (5-10 minutes)

---

### Option 3: Railway

**Pros**: Simple deployment, generous free tier
**Cons**: Newer platform

#### Steps:

1. **Install Railway CLI**
   ```bash
   npm i -g @railway/cli
   ```

2. **Login**
   ```bash
   railway login
   ```

3. **Initialize Project**
   ```bash
   railway init
   ```

4. **Set Environment Variables**
   ```bash
   railway variables set OPENAI_API_KEY=your-key
   ```

5. **Deploy**
   ```bash
   railway up
   ```

6. **Get URL**
   ```bash
   railway open
   ```

---

### Option 4: Docker + Any Cloud Provider

#### Create `Dockerfile`:

```dockerfile
FROM maven:3.8.6-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-slim
WORKDIR /app
COPY --from=build /app/target/voice-rag-assistant-1.0.0.jar app.jar
EXPOSE 8762
ENV OPENAI_API_KEY=""
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### Build and Run:

```bash
# Build
docker build -t voice-rag-assistant .

# Run locally
docker run -p 8762:8762 -e OPENAI_API_KEY=your-key voice-rag-assistant

# Push to Docker Hub
docker tag voice-rag-assistant yourusername/voice-rag-assistant
docker push yourusername/voice-rag-assistant
```

#### Deploy to:

**Google Cloud Run**:
```bash
gcloud run deploy voice-rag-assistant \
  --image yourusername/voice-rag-assistant \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars OPENAI_API_KEY=your-key
```

**AWS ECS/Fargate**: Use AWS Console to create task definition and service

**Azure Container Instances**:
```bash
az container create \
  --resource-group myResourceGroup \
  --name voice-rag-assistant \
  --image yourusername/voice-rag-assistant \
  --dns-name-label voice-rag-assistant \
  --ports 8762 \
  --environment-variables OPENAI_API_KEY=your-key
```

---

### Option 5: Traditional VPS (DigitalOcean, Linode, AWS EC2)

#### Steps:

1. **Create VPS** (Ubuntu 22.04 recommended)

2. **SSH into server**
   ```bash
   ssh root@your-server-ip
   ```

3. **Install Java**
   ```bash
   sudo apt update
   sudo apt install openjdk-17-jdk -y
   ```

4. **Upload JAR file**
   ```bash
   scp target/voice-rag-assistant-1.0.0.jar root@your-server-ip:/opt/app.jar
   ```

5. **Create systemd service** (`/etc/systemd/system/voice-rag.service`):
   ```ini
   [Unit]
   Description=Voice RAG Assistant
   After=network.target

   [Service]
   Type=simple
   User=root
   Environment="OPENAI_API_KEY=your-key"
   ExecStart=/usr/bin/java -jar /opt/app.jar
   Restart=always

   [Install]
   WantedBy=multi-user.target
   ```

6. **Start service**
   ```bash
   sudo systemctl daemon-reload
   sudo systemctl enable voice-rag
   sudo systemctl start voice-rag
   sudo systemctl status voice-rag
   ```

7. **Setup Nginx reverse proxy** (optional but recommended):
   ```nginx
   server {
       listen 80;
       server_name yourdomain.com;

       location / {
           proxy_pass http://localhost:8762;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
       }
   }
   ```

---

## 🔒 Production Checklist

- [ ] SSL/HTTPS enabled
- [ ] Environment variables secured
- [ ] Rate limiting implemented
- [ ] Monitoring setup (logs, metrics)
- [ ] Backup strategy for vector store
- [ ] CDN for static assets (optional)
- [ ] Domain name configured
- [ ] Error tracking (Sentry, etc.)

## 📊 Monitoring

### Heroku:
```bash
heroku logs --tail
heroku metrics
```

### Docker:
```bash
docker logs -f container-id
docker stats
```

## 🐛 Common Issues

### Port Issues
- Ensure `server.port` uses `${PORT:8762}` for cloud platforms
- Check firewall rules

### Memory Issues
- Increase heap size: `-Xmx512m` or `-Xmx1g`
- Use environment variable: `JAVA_TOOL_OPTIONS=-Xmx512m`

### API Key Issues
- Verify environment variable is set
- Check for typos
- Ensure no quotes in env var

## 💰 Cost Estimates

| Platform | Free Tier | Paid Tier |
|----------|-----------|-----------|
| Heroku | 550 hours/month | $7/month (Hobby) |
| Render | 750 hours/month | $7/month (Starter) |
| Railway | $5 credit/month | Pay as you go |
| DigitalOcean | - | $6/month (Basic Droplet) |

**OpenAI Costs** (estimated):
- ~$0.002 per query (embedding + completion)
- 1000 queries ≈ $2

## 🎥 Recording Demo Video

### Tools:
- **Windows**: OBS Studio, Camtasia
- **macOS**: QuickTime, ScreenFlow
- **Web**: Loom

### What to show:
1. Open the web app
2. Click microphone and ask a question
3. Show voice recognition working
4. Show assistant responding with voice
5. Demonstrate different intents (returns, order status)
6. Show latency metrics
7. Demonstrate barge-in (interrupt bot)

### Duration: 2-3 minutes

---

## ✅ Post-Deployment

1. **Test the deployed app thoroughly**
2. **Update README with live demo URL**
3. **Upload demo video to YouTube/Loom**
4. **Share repository link**

## 🆘 Support

If you encounter issues:
1. Check application logs
2. Verify environment variables
3. Test OpenAI API key separately
4. Check platform-specific documentation

---

**Need help?** Create an issue in the repository!

