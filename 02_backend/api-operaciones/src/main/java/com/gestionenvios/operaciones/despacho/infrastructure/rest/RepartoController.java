package com.gestionenvios.operaciones.despacho.infrastructure.rest;

import com.gestionenvios.operaciones.despacho.application.port.in.RepartoUseCase;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.CerrarManifiestoRequest;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.IniciarRepartoRequest;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.ManifiestoListadoResponse;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.ManifiestoResponse;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.RegistrarEntregaRequest;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.RegistrarNoEntregaRequest;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.mapper.ManifiestoRestMapper;
import com.gestionenvios.operaciones.shared.rest.BaseResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Reparto", description = "Gestión de salidas y entregas")
@RestController
@RequestMapping("/reparto/manifiestos")
@RequiredArgsConstructor
public class RepartoController {

    private final RepartoUseCase repartoUseCase;
    private final ManifiestoRestMapper manifiestoRestMapper;

    @Operation(summary = "Iniciar reparto", description = "Registrar inicio reparto.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reparto iniciado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Manifiesto no encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "El manifiesto o el repartidor no permiten iniciar reparto", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/salida")
    public ResponseEntity<BaseResult<ManifiestoResponse>> iniciarReparto(
            @Parameter(description = "ID del manifiesto") @PathVariable("id") UUID manifiestoId,
            @Valid @RequestBody IniciarRepartoRequest request) {

        var manifiesto = repartoUseCase.iniciarReparto(
                manifiestoId,
                request.repartidorId());

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Reparto iniciado correctamente",
                        manifiestoRestMapper.toResponse(manifiesto)));
    }

    @Operation(summary = "Registrar entrega", description = "Registra entrega.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrega registrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Manifiesto o envío no encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "La operación no está permitida", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/envios/{codigoSeguimiento}/entrega")
    public ResponseEntity<BaseResult<Void>> registrarEntrega(
            @PathVariable("id") UUID manifiestoId,
            @PathVariable("codigoSeguimiento") String codigoSeguimiento,
            @Valid @RequestBody RegistrarEntregaRequest request) {

        repartoUseCase.registrarEntrega(
                manifiestoId,
                codigoSeguimiento,
                request.repartidorId(),
                request.recibidoPor());

        return ResponseEntity.ok(
                new BaseResult<Void>(
                        HttpStatus.OK.value(),
                        "Entrega registrada correctamente",
                        null));
    }

    @Operation(summary = "Registrar no entrega", description = "Registra una no entrega.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Novedad en la entrega registrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Manifiesto o envío no encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "La operación no está permitida", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/envios/{codigoSeguimiento}/no-entrega")
    public ResponseEntity<BaseResult<Void>> registrarNoEntrega(
            @PathVariable("id") UUID manifiestoId,
            @PathVariable("codigoSeguimiento") String codigoSeguimiento,
            @Valid @RequestBody RegistrarNoEntregaRequest request) {

        repartoUseCase.registrarNoEntrega(
                manifiestoId,
                codigoSeguimiento,
                request.repartidorId(),
                request.observacion());

        return ResponseEntity.ok(
                new BaseResult<Void>(
                        HttpStatus.OK.value(),
                        "No entrega registrada correctamente",
                        null));
    }

    @Operation(summary = "Cerrar manifiesto", description = "Cierra el manifiesto cuando todos sus envíos tienen resultado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Manifiesto cerrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Manifiesto no encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "El manifiesto no permite el cierre", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/cierre")
    public ResponseEntity<BaseResult<ManifiestoResponse>> cerrarManifiesto(
            @Parameter(description = "ID del manifiesto") @PathVariable("id") UUID manifiestoId,
            @Valid @RequestBody CerrarManifiestoRequest request) {

        var manifiesto = repartoUseCase.cerrarManifiesto(
                manifiestoId,
                request.repartidorId());

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Manifiesto cerrado correctamente",
                        manifiestoRestMapper.toResponse(manifiesto)));
    }


    @Operation(summary = "Listar manifiestos pendientes", description = "Lista los manifiestos en estado PREPARADO del repartidor.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de manifiestos pendientes"),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/pendientes")
    public ResponseEntity<BaseResult<List<ManifiestoListadoResponse>>> listarManifiestosPendientes(
            @Parameter(description = "ID del repartidor") @RequestParam("repartidorId") UUID repartidorId) {

        var manifiestos = repartoUseCase.listarManifiestosPendientes(repartidorId)
                .stream()
                .map(manifiestoRestMapper::toResponse)
                .toList();

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        manifiestos.size() > 0 ? "Manifiestos pendientes listados correctamente" : "No hay manifiestos pendientes",
                        manifiestos));
    }
}