package com.dainleaders.resource;

import com.dainleaders.dto.request.BadgeIssueRequest;
import com.dainleaders.dto.request.BadgeBulkIssueRequest;
import com.dainleaders.dto.response.TicketResponse;
import com.dainleaders.service.BadgeGatewayService;
import com.dainleaders.service.ProxyService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/badges")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BadgeResource {

    @Inject
    BadgeGatewayService gatewayService;

    @Inject
    ProxyService proxyService;

    // ========================
    // Command (MQ)
    // ========================

    /** 단일 발급 → Redis Streams produce */
    @POST
    @Path("/issue")
    public Response issue(BadgeIssueRequest req) {
        String ticketId = gatewayService.issueRequest(req);
        return Response.accepted(
                TicketResponse.builder()
                        .ticketId(ticketId)
                        .status("PENDING")
                        .message("발급 요청이 접수되었습니다.")
                        .build()
        ).build();
    }

    /** 다량 발급 → Redis Streams produce */
    @POST
    @Path("/bulk-issue")
    public Response bulkIssue(BadgeBulkIssueRequest req) {
        String ticketId = gatewayService.bulkIssueRequest(req);
        return Response.accepted(
                TicketResponse.builder()
                        .ticketId(ticketId)
                        .status("PENDING")
                        .message("다량 발급 요청이 접수되었습니다.")
                        .build()
        ).build();
    }

    // ========================
    // Query (HTTP Proxy → Spring)
    // ========================

    /** 발급 상태 조회 */
    @GET
    @Path("/status/{ticketId}")
    public Response status(@PathParam("ticketId") String ticketId) {
        return proxyService.get("/badges/" + ticketId + "/status");
    }

    /** 배지 조회 */
    @GET
    @Path("/{ticketId}")
    public Response getBadge(@PathParam("ticketId") String ticketId) {
        return proxyService.get("/badges/" + ticketId);
    }

    /** 배지 검증 (Spring → Go) */
    @GET
    @Path("/{badgeId}/verify")
    public Response verify(@PathParam("badgeId") String badgeId) {
        return proxyService.get("/badges/" + badgeId + "/verify");
    }
}