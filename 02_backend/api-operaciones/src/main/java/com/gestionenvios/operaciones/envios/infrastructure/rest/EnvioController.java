package com.gestionenvios.operaciones.envios.infrastructure.rest;

import com.gestionenvios.operaciones.envios.application.model.EnvioDetalle;
import com.gestionenvios.operaciones.envios.application.model.EnvioListado;
import com.gestionenvios.operaciones.envios.application.port.in.EnvioUseCase;
import com.gestionenvios.operaciones.envios.domain.model.Envio;
import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;
import com.gestionenvios.operaciones.envios.domain.model.Paquete;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.ActualizarDestinatarioRequest;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.EnvioListadoResponse;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.EnvioResponse;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.PaqueteResponse;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.RegistrarEnvioRequest;
import com.gestionenvios.operaciones.envios.infrastructure.rest.dto.RegistrarPaqueteRequest;
import com.gestionenvios.operaciones.envios.infrastructure.rest.mapper.EnvioRestMapper;
import com.gestionenvios.operaciones.shared.model.Pagina;
import com.gestionenvios.operaciones.shared.rest.BaseResult;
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
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@Tag(name = "Envíos", description = "Registro y consulta de envíos")
@RestController
@RequestMapping("/envios")
@RequiredArgsConstructor
public class EnvioController {

    private final EnvioUseCase envioUseCase;
    private final EnvioRestMapper envioRestMapper;

    @Operation(summary = "Registrar envío", description = "Registra un envío")
    @ApiResponses({
            @ApiResponse(
                responseCode = "201", 
                description = "Envío registrado"
            ),
            @ApiResponse(
                responseCode = "400", 
                description = "Datos de registro inválidos", 
                content = @Content(mediaType = "application/problem+json", 
                schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @PostMapping
    public ResponseEntity<BaseResult<EnvioResponse>> registrarEnvio(
            @Valid @RequestBody RegistrarEnvioRequest request) {

        Envio envio = envioRestMapper.toDomain(request);

        List<Paquete> paquetes = envioRestMapper
                .toDomainPaquetes(request.paquetes());

        EnvioDetalle registrado = envioUseCase.registrarEnvio(
                envio,
                paquetes);

        EnvioResponse response = envioRestMapper.toResponse(registrado);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new BaseResult<>(
                        HttpStatus.CREATED.value(),
                        "Envío registrado correctamente",
                        response));
    }

    @Operation(
        summary = "Agregar paquete",
        description = "Agrega un paquete a un envío."
    )
    @ApiResponses({
            @ApiResponse(                    
                    responseCode = "201",
                    description = "Paquete registrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos",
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
                    description = "El envío ya no admite paquetes",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @PostMapping("/{codigoSeguimiento}/paquetes")
    public ResponseEntity<BaseResult<List<PaqueteResponse>>> agregarPaquetes(
            @PathVariable("codigoSeguimiento") String codigoSeguimiento,
            @RequestBody @NotEmpty
            List<@NotNull @Valid RegistrarPaqueteRequest> request) {

        var paquetes = envioRestMapper.toDomainPaquetes(request);

        var registrados = envioUseCase.agregarPaquetes(
                codigoSeguimiento,
                paquetes
        );

        var response = registrados.stream()
                .map(envioRestMapper::toResponse)
                .toList();

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new BaseResult<>(
                        201,
                        "Paquetes registrados correctamente",
                        response
                )
        );
    }

    @Operation(
        summary = "Consultar envío", 
        description = "Busca por código de seguimiento")
    @ApiResponses({
            @ApiResponse(
                responseCode = "200", 
                description = "Envío encontrado"),
            @ApiResponse(
                responseCode = "400", 
                description = "Parámetros inválidos", 
                content = @Content(mediaType = "application/problem+json", 
                schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(
                responseCode = "404", 
                description = "Envío no encontrado", 
                content = @Content(
                    mediaType = "application/problem+json", 
                    schema = @Schema(implementation = ProblemDetail.class))
                )
    })
    @GetMapping("/{codigoSeguimiento}")
    public ResponseEntity<BaseResult<EnvioResponse>> buscarEnvioPorCodigoSeguimiento(
            @Parameter(description = "Código de seguimiento", example = "1000000001") 
            @PathVariable String codigoSeguimiento,

            @Parameter(description = "Indica si se incluyen los paquetes", example = "true") 
            @RequestParam(defaultValue = "false") boolean incluirPaquetes) {

        EnvioDetalle detalle = envioUseCase.buscarEnvioPorCodigoSeguimiento(
                codigoSeguimiento,
                incluirPaquetes);

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Envío encontrado",
                        envioRestMapper.toResponse(detalle)));
    }


    @Operation(
        summary = "Actualizar destinatario", 
        description = "Actualiza los datos de entrega.")
    @ApiResponses({
            @ApiResponse(
                responseCode = "200", 
                description = "Destinatario actualizado correctamente"
            ),
            @ApiResponse(
                responseCode = "400", 
                description = "Datos inválidos", 
                content = @Content(mediaType = "application/problem+json", 
                schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(
                responseCode = "404", 
                description = "Envío no encontrado", 
                content = @Content(
                    mediaType = "application/problem+json", 
                    schema = @Schema(implementation = ProblemDetail.class))
                ),
            @ApiResponse(
                responseCode = "409", 
                description = "El envío ya no está en estado INGRESADO", 
                content = @Content(
                    mediaType = "application/problem+json", 
                    schema = @Schema(implementation = ProblemDetail.class))
                )
    })
    @PutMapping("/{codigoSeguimiento}/destinatario")
    public ResponseEntity<BaseResult<EnvioResponse>> actualizarDestinatario(
            @Parameter(description = "Código de seguimiento del envío", example = "1000000001")
            @PathVariable String codigoSeguimiento,
            @Valid @RequestBody ActualizarDestinatarioRequest request) {

        EnvioDetalle actualizado = envioUseCase.actualizarDestinatario(
                codigoSeguimiento,
                envioRestMapper.toDomain(request)
        );

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Destinatario actualizado correctamente",
                        envioRestMapper.toResponse(actualizado)
                )
        );
    }

    @Operation(
        summary = "Listar envíos",
        description = "Listado de envíos."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Consulta realizada correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetros inválidos",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @GetMapping
    public ResponseEntity<BaseResult<Pagina<EnvioListadoResponse>>> listarEnvios(
            @Parameter(description = "Código, destinatario o cliente")
            @RequestParam(defaultValue = "") String filtro,

            @Parameter(description = "Estado del envío")
            @RequestParam(required = false) EstadoEnvio estado,

            @Parameter(description = "Ciudad de entrega", example = "Lima")
            @RequestParam(name = "ciudadEntrega", required = false)
            String ciudadEntrega,

            @Parameter(
                    description = "Fecha inicial",
                    example = "2026-11-28T00:00:00-05:00"
            )
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime fechaDesde,

            @Parameter(
                    description = "Fecha final",
                    example = "2026-11-29T00:00:00-05:00"
            )
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime fechaHasta,

            @Parameter(description = "Número de página", example = "1")
            @RequestParam(name = "page", defaultValue = "1")
            @Min(value = 1, message = "La página debe ser mayor o igual a 1")
            int numeroPagina,

            @Parameter(description = "Cantidad por página", example = "10")
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "El tamaño debe ser mayor o igual a 1")
            @Max(value = 100, message = "El tamaño no debe superar 100")
            int tamanioPagina) {

        Pagina<EnvioListado> pagina = envioUseCase.listarEnvios(
                filtro,
                estado,
                ciudadEntrega,
                fechaDesde,
                fechaHasta,
                numeroPagina - 1,
                tamanioPagina
        );

        var envios = pagina.contenido()
                .stream()
                .map(envioRestMapper::toResponse)
                .toList();

        Pagina<EnvioListadoResponse> response = new Pagina<>(
                envios,
                pagina.numeroPagina() + 1,
                pagina.tamanioPagina(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Consulta de envíos realizada correctamente",
                        response
                )
        );
    }
}