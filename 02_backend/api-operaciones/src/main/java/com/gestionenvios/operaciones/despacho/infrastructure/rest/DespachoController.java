package com.gestionenvios.operaciones.despacho.infrastructure.rest;

import com.gestionenvios.operaciones.despacho.application.port.in.DespachoUseCase;
import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.CrearManifiestoRequest;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.EnvioManifiestoResponse;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.ManifiestoListadoResponse;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.ManifiestoResponse;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.mapper.ManifiestoRestMapper;
import com.gestionenvios.operaciones.shared.model.Pagina;
import com.gestionenvios.operaciones.shared.rest.BaseResult;
import com.gestionenvios.operaciones.shared.util.FechaUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Tag(name = "Despacho", description = "Gestión de manifiestos de salida")
@RestController
@RequestMapping("/despachos/manifiestos")
@RequiredArgsConstructor
public class DespachoController {

    private final DespachoUseCase despachoUseCase;
    private final ManifiestoRestMapper manifiestoRestMapper;

    @Operation(summary = "Crear manifiesto", description = "Asigna envíos a un repartidor.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Manifiesto creado"),
            @ApiResponse(responseCode = "400", description = "Datos de registro inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Envío no encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Un envío no está disponible para despacho", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<BaseResult<ManifiestoResponse>> crearManifiesto(
            @Valid @RequestBody CrearManifiestoRequest request) {

        var manifiesto = manifiestoRestMapper.toDomain(request);

        var creado = despachoUseCase.crearManifiesto(
                manifiesto,
                request.codigosSeguimiento(),
                request.registradoPor());

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new BaseResult<>(
                        HttpStatus.CREATED.value(),
                        "Manifiesto creado correctamente",
                        manifiestoRestMapper.toResponse(creado)));
    }

    @Operation(summary = "Consultar manifiesto", description = "Obtiene la cabecera del manifiesto por ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Manifiesto encontrado"),
            @ApiResponse(responseCode = "400", description = "ID inválido", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Manifiesto no encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<BaseResult<ManifiestoResponse>> buscarManifiestoPorId(
            @Parameter(description = "ID del manifiesto") @PathVariable("id") UUID manifiestoId) {

        var manifiesto = despachoUseCase.buscarManifiestoPorId(manifiestoId);

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Manifiesto encontrado",
                        manifiestoRestMapper.toResponse(manifiesto)));
    }

    @Operation(summary = "Listar envíos del manifiesto", description = "Obtiene los envíos asociados y los datos de sus clientes.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente"),
            @ApiResponse(responseCode = "400", description = "ID inválido", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Manifiesto no encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}/envios")
    public ResponseEntity<BaseResult<List<EnvioManifiestoResponse>>> listarEnvios(
            @Parameter(description = "ID del manifiesto") @PathVariable("id") UUID manifiestoId) {

        var envios = despachoUseCase.listarEnviosPorManifiestoId(manifiestoId)
                .stream()
                .map(manifiestoRestMapper::toResponse)
                .toList();

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Consulta de envíos realizada correctamente",
                        envios));
    }

    @Operation(summary = "Listar manifiestos", description = "Lista manifiestos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping
    public ResponseEntity<BaseResult<Pagina<ManifiestoListadoResponse>>> listarManifiestos(
            @Parameter(description = "Fecha inicial inclusiva", example = "2026-11-01") @RequestParam("fechaDesde") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,

            @Parameter(description = "Fecha final inclusiva", example = "2026-11-30") @RequestParam("fechaHasta") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,

            @Parameter(description = "ID del repartidor") @RequestParam(name = "repartidorId", required = false) UUID repartidorId,

            @Parameter(description = "Estado del manifiesto") @RequestParam(name = "estado", required = false) EstadoManifiesto estado,

            @Parameter(description = "Número de página, comienza en 1", example = "1") @RequestParam(name = "page", defaultValue = "1") @Min(value = 1, message = "La página debe ser mayor o igual a 1") int numeroPagina,

            @Parameter(description = "Cantidad por página, entre 1 y 100", example = "10") @RequestParam(name = "size", defaultValue = "10") @Min(value = 1, message = "El tamaño debe ser mayor o igual a 1") @Max(value = 100, message = "El tamaño no debe superar 100") int tamanioPagina) {

        var pagina = despachoUseCase.listarManifiestos(
                repartidorId,
                estado,
                FechaUtils.desde(fechaDesde),
                FechaUtils.hasta(fechaHasta),
                numeroPagina - 1,
                tamanioPagina);

        var manifiestos = pagina.contenido()
                .stream()
                .map(manifiestoRestMapper::toResponse)
                .toList();

        var response = new Pagina<>(
                manifiestos,
                pagina.numeroPagina() + 1,
                pagina.tamanioPagina(),
                pagina.totalElementos(),
                pagina.totalPaginas());

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Consulta de manifiestos realizada correctamente",
                        response));
    }

    @Operation(summary = "Retirar envío", description = "Retira un envío de un manifiesto.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Envío retirado correctamente"),
            @ApiResponse(responseCode = "400", description = "Parámetros u operador inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Manifiesto o envío no encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "El manifiesto o el envío no permiten el retiro", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}/envios/{codigoSeguimiento}")
    public ResponseEntity<BaseResult<Void>> retirarEnvioDelManifiesto(
            @Parameter(description = "ID del manifiesto") @PathVariable("id") UUID manifiestoId,

            @Parameter(description = "Código de seguimiento del envío") @PathVariable("codigoSeguimiento") String codigoSeguimiento,

            @Parameter(description = "ID del operador que realiza el retiro") @RequestParam("registradoPor") UUID registradoPor) {

        despachoUseCase.retirarEnvioDelManifiesto(
                manifiestoId,
                codigoSeguimiento,
                registradoPor);

        return ResponseEntity.ok(
                new BaseResult<Void>(
                        HttpStatus.OK.value(),
                        "Envío retirado correctamente",
                        null));
    }
}