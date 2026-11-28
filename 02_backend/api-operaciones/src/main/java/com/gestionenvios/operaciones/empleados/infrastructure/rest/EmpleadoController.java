package com.gestionenvios.operaciones.empleados.infrastructure.rest;

import com.gestionenvios.operaciones.empleados.application.port.in.EmpleadoUseCase;
import com.gestionenvios.operaciones.empleados.domain.model.Empleado;
import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;
import com.gestionenvios.operaciones.empleados.infrastructure.rest.dto.*;
import com.gestionenvios.operaciones.empleados.infrastructure.rest.mapper.EmpleadoRestMapper;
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
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Empleados", description = "Gestión de empleados")
@RestController
@RequestMapping("/empleados")
@RequiredArgsConstructor
public class EmpleadoController {

    private final EmpleadoUseCase empleadoUseCase;
    private final EmpleadoRestMapper empleadoRestMapper;

    @Operation(
            summary = "Registrar empleado",
            description = "Registra un empleado activo."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Empleado registrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @PostMapping
    public ResponseEntity<BaseResult<EmpleadoResponse>> registrarEmpleado(
            @Valid @RequestBody RegistrarEmpleadoRequest request) {

        Empleado empleado = empleadoRestMapper.toDomain(request);

        Empleado registrado = empleadoUseCase.registrarEmpleado(empleado);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new BaseResult<>(
                        HttpStatus.CREATED.value(),
                        "Empleado registrado correctamente",
                        empleadoRestMapper.toResponse(registrado)
                )
        );
    }

    @Operation(
            summary = "Buscar empleado",
            description = "Obtiene un empleado por su ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Empleado encontrado"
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
                    description = "Empleado no encontrado",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<BaseResult<EmpleadoResponse>> buscarEmpleadoPorId(
            @Parameter(description = "ID del empleado")
            @PathVariable("id") UUID empleadoId) {

        Empleado empleado = empleadoUseCase.buscarEmpleadoPorId(empleadoId);

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Empleado encontrado",
                        empleadoRestMapper.toResponse(empleado)
                )
        );
    }

    @Operation(
            summary = "Actualizar empleado",
            description = "Actualiza el nombre y rol del empleado."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Empleado actualizado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos o ID inválidos",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Empleado no encontrado",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<BaseResult<EmpleadoResponse>> actualizarEmpleado(
            @Parameter(description = "ID del empleado")
            @PathVariable("id") UUID empleadoId,
            @Valid @RequestBody ActualizarEmpleadoRequest request) {

        Empleado empleado = empleadoRestMapper.toDomain(request);

        Empleado actualizado = empleadoUseCase.actualizarEmpleado(
                empleadoId,
                empleado
        );

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Empleado actualizado correctamente",
                        empleadoRestMapper.toResponse(actualizado)
                )
        );
    }

    @Operation(
            summary = "Cambiar estado del empleado",
            description = "Activa o desactiva un empleado."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Estado actualizado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos o ID inválidos",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Empleado no encontrado",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @PatchMapping("/{id}/estado")
    public ResponseEntity<BaseResult<EmpleadoResponse>> cambiarEstadoEmpleado(
            @Parameter(description = "ID del empleado")
            @PathVariable("id") UUID empleadoId,
            @Valid @RequestBody CambiarEstadoEmpleadoRequest request) {

        Empleado actualizado = empleadoUseCase.cambiarEstadoEmpleado(
                empleadoId,
                request.activo()
        );

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Estado actualizado correctamente",
                        empleadoRestMapper.toResponse(actualizado)
                )
        );
    }

    @Operation(
            summary = "Listar empleados",
            description = "Lista empleados paginados con filtros por nombre, rol y estado."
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
    public ResponseEntity<BaseResult<Pagina<EmpleadoResponse>>> listarEmpleados(
            @Parameter(description = "Búsqueda por nombre", example = "Juan")
            @RequestParam(name = "filtro", defaultValue = "") String filtro,

            @Parameter(description = "Rol del empleado")
            @RequestParam(name = "rol", required = false) RolEmpleado rol,

            @Parameter(description = "true: activos; false: inactivos; omitir: todos")
            @RequestParam(name = "activo", required = false) Boolean activo,

            @Parameter(description = "Número de página, comienza en 1", example = "1")
            @RequestParam(name = "page", defaultValue = "1")
            @Min(value = 1, message = "La página debe ser mayor o igual a 1")
            int numeroPagina,

            @Parameter(description = "Cantidad por página, entre 1 y 100", example = "10")
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "El tamaño debe ser mayor o igual a 1")
            @Max(value = 100, message = "El tamaño no debe superar 100")
            int tamanioPagina) {

        Pagina<Empleado> pagina = empleadoUseCase.listarEmpleados(
                filtro,
                rol,
                activo,
                numeroPagina - 1,
                tamanioPagina
        );

        var empleados = pagina.contenido()
                .stream()
                .map(empleadoRestMapper::toResponse)
                .toList();

        Pagina<EmpleadoResponse> response = new Pagina<>(
                empleados,
                pagina.numeroPagina() + 1,
                pagina.tamanioPagina(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Consulta de empleados realizada correctamente",
                        response
                )
        );
    }
}