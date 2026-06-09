# OpenBadge 로컬 K8s 실행 가이드

## 디렉토리 구조
```
openbadge/
├── Dockerfile.api-gw        ← Quarkus
├── Dockerfile.core          ← Spring Boot
├── Dockerfile.core-anchor   ← Go
├── k8s/
│   ├── namespace.yaml
│   ├── redis.yaml
│   ├── api-gw.yaml
│   ├── core.yaml
│   └── core-anchor.yaml
├── api-gw/
├── core/
└── core-anchor/
```

## 실행 순서

### 1. minikube 시작
```bash
minikube start --driver=docker --cpus=4 --memory=4096
```

### 2. minikube Docker 환경 연결 (필수!)
```bash
eval $(minikube docker-env)
```

### 3. 이미지 빌드 (openbadge/ 루트에서)
```bash
docker build -f Dockerfile.api-gw      -t openbadge/api-gw:latest .
docker build -f Dockerfile.core        -t openbadge/core:latest .
docker build -f Dockerfile.core-anchor -t openbadge/core-anchor:latest .
```

### 4. K8s 리소스 적용
```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/redis.yaml
kubectl apply -f k8s/api-gw.yaml
kubectl apply -f k8s/core.yaml
kubectl apply -f k8s/core-anchor.yaml
```

### 5. 상태 확인
```bash
kubectl get all -n openbadge
```

### 6. api-gw 외부 접근
```bash
minikube service api-gw -n openbadge
```

## replicas 조절 (부하 테스트용)
```bash
kubectl scale deployment core        --replicas=3 -n openbadge
kubectl scale deployment core-anchor --replicas=3 -n openbadge
kubectl scale deployment api-gw      --replicas=3 -n openbadge
```

## 로그 확인
```bash
kubectl logs -f deployment/api-gw      -n openbadge
kubectl logs -f deployment/core        -n openbadge
kubectl logs -f deployment/core-anchor -n openbadge
```

## Redis Stream 모니터링
```bash
# 쌓인 메시지 수 확인
kubectl exec -n openbadge deploy/redis -- redis-cli XLEN stream:badge:issuance
kubectl exec -n openbadge deploy/redis -- redis-cli XLEN stream:badge:anchor

# Consumer Group 상태
kubectl exec -n openbadge deploy/redis -- redis-cli XINFO GROUPS stream:badge:anchor
```

## 트래픽 흐름
```
Client
  ↓ HTTP :8080 (NodePort)
api-gw (Quarkus)          → Redis Stream (stream:badge:issuance)
                                    ↓ XREADGROUP
                          core (Spring Boot)  → Redis Stream (stream:badge:anchor)
                                                        ↓ XREADGROUP
                                              core-anchor (Go) → 블록체인 앵커링
```
