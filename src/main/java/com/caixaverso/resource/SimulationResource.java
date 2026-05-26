package com.caixaverso.resource;

import com.caixaverso.model.Simulation;
import com.caixaverso.service.SimulationService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.UUID;

/**
 * Camada de transporte REST.
 * Responsabilidade exclusiva: receber a requisicao, validar entrada e delegar ao Service.
 * Nenhuma regra de negocio aqui.
 */
@Path("/simulations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Simulacoes", description = "Simulacao de financiamentos com juros compostos")
public class SimulationResource {

    @Inject
    SimulationService service;

    // ── POST /simulations ────────────────────────────────────────────────────

    @POST
    @Operation(
        summary = "Criar simulacao",
        description = "Calcula juros compostos mes a mes, persiste e retorna o resultado completo com memoria de calculo."
    )
    @APIResponses({
        @APIResponse(responseCode = "201", description = "Simulacao criada com sucesso",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                schema = @Schema(implementation = Simulation.class))),
        @APIResponse(responseCode = "400", description = "Parametros de entrada invalidos")
    })
    public Response create(@Valid SimulationRequest request) {
        Simulation sim = service.simulate(
                request.valorInicial,
                request.taxaJurosMensal,
                request.prazoMeses
        );
        return Response.status(Response.Status.CREATED).entity(sim).build();
    }

    // ── GET /simulations/{id} ────────────────────────────────────────────────

    @GET
    @Path("/{id}")
    @Operation(
        summary = "Consultar simulacao",
        description = "Retorna a simulacao completa com todos os parametros de entrada, totais e memoria de calculo."
    )
    @APIResponses({
        @APIResponse(responseCode = "200", description = "Simulacao encontrada",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                schema = @Schema(implementation = Simulation.class))),
        @APIResponse(responseCode = "404", description = "Simulacao nao encontrada")
    })
    public Response get(
            @Parameter(description = "UUID da simulacao", required = true)
            @PathParam("id") UUID id) {

        Simulation sim = service.findById(id);
        if (sim == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"erro\":\"Simulacao nao encontrada\"}")
                    .build();
        }
        return Response.ok(sim).build();
    }
}
