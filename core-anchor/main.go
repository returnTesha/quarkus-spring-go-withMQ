package main

import (
	"context"
	"log"
	"os"
	"os/signal"
	"syscall"

	"dainleaders/core-anchor/anchor"
	"dainleaders/core-anchor/api"
	"dainleaders/core-anchor/config"
	"dainleaders/core-anchor/stream"

	"github.com/redis/go-redis/v9"
)

func main() {
	cfg := config.Load()

	// Redis 연결
	rdb := redis.NewClient(&redis.Options{
		Addr: cfg.RedisAddr,
	})
	defer rdb.Close()

	ctx, cancel := context.WithCancel(context.Background())
	defer cancel()

	// Redis 연결 확인
	if err := rdb.Ping(ctx).Err(); err != nil {
		log.Fatalf("[main] Redis 연결 실패: %v", err)
	}
	log.Println("[main] Redis 연결 성공")

	// Handler
	handler := anchor.NewHandler()

	// Consumer 시작 (고루틴 - MQ)
	consumer := stream.NewConsumer(rdb, cfg, handler)
	consumer.Start(ctx)

	// HTTP 서버 시작 (고루틴)
	server := api.NewServer(handler)
	go func() {
		if err := server.Start(cfg.HttpPort); err != nil {
			log.Printf("[main] HTTP 서버 종료: %v", err)
		}
	}()

	log.Println("[main] core-anchor 시작 완료")

	// graceful shutdown
	quit := make(chan os.Signal, 1)
	signal.Notify(quit, syscall.SIGINT, syscall.SIGTERM)
	<-quit

	log.Println("[main] 종료 중...")
	cancel()
}
