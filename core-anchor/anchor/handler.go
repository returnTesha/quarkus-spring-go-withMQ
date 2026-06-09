package anchor

import (
	"context"
	"log"
	"time"
)

type Handler struct{}

func NewHandler() *Handler {
	return &Handler{}
}

// Issue - 배지 발급 처리
// Vault 키 꺼냄 + 서명 + Polygon 앵커링 (현재 stub)
func (h *Handler) Issue(ctx context.Context, message map[string]interface{}) error {
	ticketId := message["ticketId"]
	issuerId := message["issuerId"]
	recipientId := message["recipientId"]

	log.Printf("[anchor] 발급 처리 시작: ticketId=%v, issuerId=%v, recipientId=%v",
		ticketId, issuerId, recipientId)

	// TODO: Vault에서 개인키 꺼냄
	// TODO: Ed25519 서명
	// TODO: Polygon 앵커링

	// Polygon 처리 stub (3초)
	time.Sleep(3 * time.Second)

	log.Printf("[anchor] 발급 처리 완료: ticketId=%v", ticketId)
	return nil
}

// Verify - 배지 검증 (HTTP 요청으로 들어옴)
// Polygon에서 조회 (현재 stub)
func (h *Handler) Verify(badgeId string) (map[string]interface{}, error) {
	log.Printf("[anchor] 검증 요청: badgeId=%s", badgeId)

	// TODO: Polygon에서 배지 조회 및 검증

	// stub 응답
	return map[string]interface{}{
		"badgeId": badgeId,
		"valid":   true,
		"message": "검증 완료 (stub)",
	}, nil
}
