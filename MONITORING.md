# LMS Monitoring Guide

## Available Actuator Endpoints

### Public Endpoints (No Authentication Required)

#### Health Check
```
GET /actuator/health
```
Returns application health status including:
- Database connectivity
- Disk space
- Custom LMS health checks

#### Application Info
```
GET /actuator/info
```
Returns application metadata:
- Application name and version
- Java version
- Build information

### Admin-Only Endpoints (Requires ADMIN role)

#### Metrics
```
GET /actuator/metrics
```
Lists all available metrics

#### Specific Metric
```
GET /actuator/metrics/{metricName}
```
Example: `/actuator/metrics/http.server.requests`

#### Prometheus Metrics
```
GET /actuator/prometheus
```
Metrics in Prometheus format for integration

#### Environment
```
GET /actuator/env
```
View environment properties (sensitive data masked)

#### Loggers
```
GET /actuator/loggers
POST /actuator/loggers/{loggerName}
```
View and modify logging levels at runtime

#### Thread Dump
```
GET /actuator/threaddump
```
Get thread dump for debugging

#### Heap Dump
```
GET /actuator/heapdump
```
Download heap dump file

## Key Metrics to Monitor

### JVM Metrics
- `jvm.memory.used` - Current memory usage
- `jvm.memory.max` - Maximum memory available
- `jvm.gc.pause` - Garbage collection pauses
- `jvm.threads.live` - Live thread count

### HTTP Metrics
- `http.server.requests` - HTTP request statistics
- Response times (percentiles)
- Error rates

### System Metrics
- `system.cpu.usage` - CPU usage
- `process.uptime` - Application uptime
- `disk.free` - Available disk space

### Custom LMS Metrics
- `lms.stats.requests` - Stats endpoint requests
- Database connection pool metrics
- Custom business metrics

## Setting Up Prometheus

### 1. Install Prometheus

Download from: https://prometheus.io/download/

### 2. Configure Prometheus

Create `prometheus.yml`:
```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'lms-backend'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
    basic_auth:
      username: 'admin@lms.com'
      password: 'admin123'
```

### 3. Start Prometheus
```bash
./prometheus --config.file=prometheus.yml
```

### 4. Access Prometheus UI
```
http://localhost:9090
```

## Setting Up Grafana

### 1. Install Grafana

Download from: https://grafana.com/grafana/download

### 2. Start Grafana
```bash
./bin/grafana-server
```

### 3. Access Grafana
```
http://localhost:3000
Default credentials: admin/admin
```

### 4. Add Prometheus Data Source
- Configuration → Data Sources → Add data source
- Select Prometheus
- URL: `http://localhost:9090`
- Save & Test

### 5. Import Dashboard
- Dashboards → Import
- Use dashboard ID: `4701` (JVM Micrometer)

## Alerting Rules

### High Memory Usage
```yaml
- alert: HighMemoryUsage
  expr: jvm_memory_used_bytes / jvm_memory_max_bytes > 0.9
  for: 5m
  annotations:
    summary: "High memory usage detected"
```

### High Error Rate
```yaml
- alert: HighErrorRate
  expr: rate(http_server_requests_seconds_count{status=~"5.."}[5m]) > 0.05
  for: 5m
  annotations:
    summary: "High error rate detected"
```

## Production Checklist

- [ ] Enable HTTPS for actuator endpoints
- [ ] Restrict actuator access to internal network only
- [ ] Set up Prometheus for metrics collection
- [ ] Configure Grafana dashboards
- [ ] Set up alerting (PagerDuty, Slack, Email)
- [ ] Monitor disk space regularly
- [ ] Monitor database connection pool
- [ ] Track API response times
- [ ] Monitor error rates
- [ ] Set up log aggregation (ELK, Splunk)