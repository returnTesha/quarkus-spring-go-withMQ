package api

import (
	"log"

	"dainleaders/core-anchor/anchor"

	"github.com/gofiber/fiber/v2"
)

type Server struct {
	app     *fiber.App
	handler *anchor.Handler
}

func NewServer(handler *anchor.Handler) *Server {
	app := fiber.New()
	s := &Server{app: app, handler: handler}
	s.routes()
	return s
}

func (s *Server) routes() {
	s.app.Get("/health", func(c *fiber.Ctx) error {
		return c.JSON(fiber.Map{"status": "ok"})
	})

	// Spring → Go 검증 요청
	s.app.Get("/verify/:badgeId", func(c *fiber.Ctx) error {
		badgeId := c.Params("badgeId")
		result, err := s.handler.Verify(badgeId)
		if err != nil {
			log.Printf("[api] 검증 실패: %v", err)
			return c.Status(500).JSON(fiber.Map{"error": err.Error()})
		}
		return c.JSON(result)
	})
}

func (s *Server) Start(port string) error {
	log.Printf("[api] HTTP 서버 시작: %s", port)
	return s.app.Listen(port)
}
