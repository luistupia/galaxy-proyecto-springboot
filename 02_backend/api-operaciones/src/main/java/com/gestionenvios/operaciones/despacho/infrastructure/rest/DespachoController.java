package com.gestionenvios.operaciones.despacho.infrastructure.rest;

import com.gestionenvios.operaciones.despacho.application.port.in.DespachoUseCase;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.CrearManifiestoRequest;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.EnvioManifiestoResponse;
import com.gestionenvios.operaciones.despacho.infrastructure.rest.dto.ManifiestoResponse;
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

@Tag(name = "Despacho", description = "Gestión de manifiestos de salida")
@RestController
@RequestMapping("/despachos/manifiestos")
@RequiredArgsConstructor
public class DespachoController {

    private final DespachoUseCase despachoUseCase;
    private final ManifiestoRestMapper manifiestoRestMapper;

    @Operation(
            summary = "Crear manifiesto",
            description = "Asigna envíos a un repartidor."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Manifiesto creado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de registro inválidos",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Envío no encontrado",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Un envío no está disponible para despacho",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @PostMapping
    public ResponseEntity<BaseResult<ManifiestoResponse>> crearManifiesto(
            @Valid @RequestBody CrearManifiestoRequest request) {

        var manifiesto = manifiestoRestMapper.toDomain(request);

        var creado = despachoUseCase.crearManifiesto(
                manifiesto,
                request.codigosSeguimiento(),
                request.registradoPor()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new BaseResult<>(
                        HttpStatus.CREATED.value(),
                        "Manifiesto creado correctamente",
                        manifiestoRestMapper.toResponse(creado)
                )
        );
    }

    @Operation(
            summary = "Consultar manifiesto",
            description = "Obtiene la cabecera del manifiesto por ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Manifiesto encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID inválido",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Manifiesto no encontrado",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<BaseResult<ManifiestoResponse>> buscarManifiestoPorId(
            @Parameter(description = "ID del manifiesto")
            @PathVariable("id") UUID manifiestoId) {

        var manifiesto = despachoUseCase.buscarManifiestoPorId(manifiestoId);

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Manifiesto encontrado",
                        manifiestoRestMapper.toResponse(manifiesto)
                )
        );
    }

    @Operation(
            summary = "Listar envíos del manifiesto",
            description = "Obtiene los envíos asociados y los datos de sus clientes."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Consulta realizada correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID inválido",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Manifiesto no encontrado",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @GetMapping("/{id}/envios")
    public ResponseEntity<BaseResult<List<EnvioManifiestoResponse>>> listarEnvios(
            @Parameter(description = "ID del manifiesto")
            @PathVariable("id") UUID manifiestoId) {

        var envios = despachoUseCase.listarEnviosPorManifiestoId(manifiestoId)
                .stream()
                .map(manifiestoRestMapper::toResponse)
                .toList();

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Consulta de envíos realizada correctamente",
                        envios
                )
        );
    }
}