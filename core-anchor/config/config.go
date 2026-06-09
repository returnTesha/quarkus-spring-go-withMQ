package config

import "os"

type Config struct {
	RedisAddr    string
	StreamAnchor string
	GroupAnchor  string
	ConsumerName string
	WorkerCount  int
	HttpPort     string
}

func Load() *Config {
	return &Config{
		RedisAddr:    getEnv("REDIS_ADDR", "localhost:6379"),
		StreamAnchor: getEnv("STREAM_ANCHOR", "stream:badge:anchor"),
		GroupAnchor:  getEnv("GROUP_ANCHOR", "badge-anchor-group"),
		ConsumerName: getEnv("CONSUMER_NAME", "anchor-consumer-"+hostname()),
		WorkerCount:  5, // 워커 수 (고루틴)
		HttpPort:     getEnv("HTTP_PORT", ":8082"),
	}
}

func hostname() string {
	h, err := os.Hostname()
	if err != nil {
		return "unknown"
	}
	return h
}

func getEnv(key, fallback string) string {
	if v := os.Getenv(key); v != "" {
		return v
	}
	return fallback
}
