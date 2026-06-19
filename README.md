

https://github.com/user-attachments/assets/c2fa2016-4edd-45be-a96a-7409876cedc9

[Quarkus - spring - Fiber로 연결]

*각 구간들을 Redis Stream을 사용하여 MQ로 구성
*Quarkus - API gateway
*Spring - BL 
*Fiber - Blockchain 등 기타 로직 수행
*kubernetes환경에서 실행 - minikube사용




1. gateway에서 넘어오는 데이터들을 spring에서 빨리 못치는 현상 확인 > spirng deployment replicas 6으로 증가
2. 다음 병목으로 Fiber에서 버틀랙 발생확인 > fiber deployment replicas 6으로 증가
3. kubernetes deployment replica운용으로 데이터 처리 확인



- replicas를 늘리더라도 MQ처리를 분배안하는 경우 발생
    > 이 경우 deployment의 application에서 MQ를 할당하는 부분을 적절하게 조정필요 (시현을 위해서 숫자 1로 제한)
    *기존에는 applicatoin에서 욕심을 부려서 초반 deployment가 '다 내꺼야' 해버리는 바람에 replicas로 늘어난 deployment에게 분배 못하는 현상 확인 > 이 케이스 조심 필요



