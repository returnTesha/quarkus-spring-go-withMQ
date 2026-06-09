package stream

import (
	"context"
	"log"

	"dainleaders/core-anchor/anchor"
	"github.com/redis/go-redis/v9"
)

type Worker struct {
	id        int
	jobs      <-chan redis.XMessage
	rdb       *redis.Client
	handler   *anchor.Handler
	streamKey string
	groupName string
}

func NewWorker(id int, jobs <-chan redis.XMessage, rdb *redis.Client, handler *anchor.Handler, streamKey, groupName string) *Worker {
	return &Worker{
		id:        id,
		jobs:      jobs,
		rdb:       rdb,
		handler:   handler,
		streamKey: streamKey,
		groupName: groupName,
	}
}

func (w *Worker) Start(ctx context.Context) {
	go func() {
		log.Printf("[worker-%d] 시작", w.id)
		for {
			select {
			case <-ctx.Done():
				log.Printf("[worker-%d] 종료", w.id)
				return
			case msg, ok := <-w.jobs:
				if !ok {
					return
				}
				w.process(ctx, msg)
			}
		}
	}()
}

func (w *Worker) process(ctx context.Context, msg redis.XMessage) {
	log.Printf("[worker-%d] 처리 시작: id=%s", w.id, msg.ID)

	err := w.handler.Issue(ctx, msg.Values)
	if err != nil {
		log.Printf("[worker-%d] 처리 실패: id=%s, err=%v", w.id, msg.ID, err)
		// XACK 안 함 → PEL에 남아서 reclaim 대상
		return
	}

	// 처리 완료 → XACK (PEL 제거)
	err = w.rdb.XAck(ctx, w.streamKey, w.groupName, msg.ID).Err()
	if err != nil {
		log.Printf("[worker-%d] XACK 실패: id=%s, err=%v", w.id, msg.ID, err)
		return
	}

	log.Printf("[worker-%d] XACK 완료: id=%s", w.id, msg.ID)
}
