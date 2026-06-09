package stream

import (
	"context"
	"log"
	"time"

	"dainleaders/core-anchor/anchor"
	"dainleaders/core-anchor/config"

	"github.com/redis/go-redis/v9"
)

type Consumer struct {
	rdb     *redis.Client
	cfg     *config.Config
	jobs    chan redis.XMessage
	handler *anchor.Handler
}

func NewConsumer(rdb *redis.Client, cfg *config.Config, handler *anchor.Handler) *Consumer {
	return &Consumer{
		rdb:     rdb,
		cfg:     cfg,
		jobs:    make(chan redis.XMessage, 1), // 버퍼 채널
		handler: handler,
	}
}

func (c *Consumer) Start(ctx context.Context) {
	// Consumer Group 생성
	c.initGroup(ctx)

	// 워커풀 시작
	for i := 0; i < c.cfg.WorkerCount; i++ {
		w := NewWorker(i+1, c.jobs, c.rdb, c.handler, c.cfg.StreamAnchor, c.cfg.GroupAnchor)
		w.Start(ctx)
	}

	// PEL 재처리 (별도 고루틴)
	go c.reclaimLoop(ctx)

	// 메인 consume 루프
	go c.consumeLoop(ctx)

	log.Printf("[consumer] 시작 완료 - 워커수: %d", c.cfg.WorkerCount)
}

func (c *Consumer) consumeLoop(ctx context.Context) {
	for {
		select {
		case <-ctx.Done():
			close(c.jobs)
			return
		default:
			entries, err := c.rdb.XReadGroup(ctx, &redis.XReadGroupArgs{
				Group:    c.cfg.GroupAnchor,
				Consumer: c.cfg.ConsumerName,
				Streams:  []string{c.cfg.StreamAnchor, ">"},
				Count:    1,
				Block:    2 * time.Second,
			}).Result()

			if err != nil {
				if err != redis.Nil {
					log.Printf("[consumer] XREADGROUP 오류: %v", err)
				}
				continue
			}

			for _, entry := range entries {
				for _, msg := range entry.Messages {
					c.jobs <- msg // 채널에 넣기 → 워커가 가져감
				}
			}
		}
	}
}

// PEL 재처리 - 5분 이상 미처리 메시지 reclaim
func (c *Consumer) reclaimLoop(ctx context.Context) {
	ticker := time.NewTicker(1 * time.Minute)
	defer ticker.Stop()

	for {
		select {
		case <-ctx.Done():
			return
		case <-ticker.C:
			msgs, _, err := c.rdb.XAutoClaim(ctx, &redis.XAutoClaimArgs{
				Stream:   c.cfg.StreamAnchor,
				Group:    c.cfg.GroupAnchor,
				Consumer: c.cfg.ConsumerName,
				MinIdle:  5 * time.Minute,
				Start:    "0-0",
				Count:    10,
			}).Result()

			if err != nil || len(msgs) == 0 {
				continue
			}

			log.Printf("[consumer] PEL reclaim: %d개", len(msgs))
			for _, msg := range msgs {
				select {
				case c.jobs <- msg:
					// 채널에 여유가 있어 정상적으로 들어감
				case <-ctx.Done():
					return
				default:
					// 🌟 채널이 꽉 찼다면 블로킹되지 않고 즉시 이쪽으로 빠짐
					log.Printf("[consumer] 워커풀이 바빠서 reclaim 메시지 투입을 건너뜁니다. (ID: %s)", msg.ID)
				}
			}
		}
	}
}

func (c *Consumer) initGroup(ctx context.Context) {
	err := c.rdb.XGroupCreateMkStream(ctx, c.cfg.StreamAnchor, c.cfg.GroupAnchor, "0").Err()
	if err != nil {
		log.Printf("[consumer] Consumer Group 이미 존재 또는 생성 완료: %v", err)
	} else {
		log.Printf("[consumer] Consumer Group 생성: %s", c.cfg.GroupAnchor)
	}
}
