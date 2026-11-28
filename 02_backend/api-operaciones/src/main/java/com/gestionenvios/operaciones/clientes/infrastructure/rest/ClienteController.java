package com.gestionenvios.operaciones.clientes.infrastructure.rest;

import com.gestionenvios.operaciones.clientes.application.port.in.ClienteUseCase;
import com.gestionenvios.operaciones.clientes.domain.model.Cliente;
import com.gestionenvios.operaciones.clientes.infrastructure.rest.dto.ActualizarClienteRequest;
import com.gestionenvios.operaciones.clientes.infrastructure.rest.dto.ClienteResponse;
import com.gestionenvios.operaciones.clientes.infrastructure.rest.dto.CrearClienteRequest;
import com.gestionenvios.operaciones.clientes.infrastructure.rest.mapper.ClienteRestMapper;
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
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@Tag(name = "Clientes", description = "Gestión de clientes")
@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteUseCase clienteUseCase;
    private final ClienteRestMapper clienteRestMapper;


    @Operation(
            summary = "Registrar un cliente",
            description = "Crea un cliente nuevo."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Cliente registrado correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos en el cuerpo de la petición",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Ya existe un cliente con ese número de documento",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @PostMapping
    public ResponseEntity<BaseResult<ClienteResponse>> registrarCliente(
            @Valid @RequestBody CrearClienteRequest request) {

        Cliente cliente = clienteRestMapper.toDomain(request);
        Cliente registrado = clienteUseCase.registrarCliente(cliente);
        ClienteResponse response = clienteRestMapper.toResponse(registrado);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new BaseResult<>(
                        HttpStatus.CREATED.value(),
                        "Cliente registrado correctamente",
                        response
                )
        );
    }

    @Operation(
            summary = "Buscar cliente por documento",
            description = "Obtiene los datos de un cliente registrado."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente encontrado"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente no encontrado",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @GetMapping("/documento/{numeroDocumento}")
    public ResponseEntity<BaseResult<ClienteResponse>> buscarClientePorNumeroDocumento(
            @Parameter(description = "Número de documento", example = "12345678")
            @PathVariable("numeroDocumento") String numeroDocumento) {

        Cliente cliente = clienteUseCase
                .buscarClientePorNumeroDocumento(numeroDocumento);

        ClienteResponse response = clienteRestMapper.toResponse(cliente);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new BaseResult<>(
                        HttpStatus.CREATED.value(),
                        "Cliente encontrado correctamente",
                        response
                )
        );
    }

    @Operation(
            summary = "Actualizar cliente",
            description = """
                Actualiza los datos del cliente.
                """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente actualizado correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente no encontrado",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El documento pertenece a otro cliente",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<BaseResult<ClienteResponse>> actualizarCliente(
            @Parameter(
                    description = "ID del cliente que se actualizará",
                    example = "3b562e58-9e41-4dc0-a693-d8ec9aa3c225"
            )
            @PathVariable("id") UUID clienteId,
            @Valid @RequestBody ActualizarClienteRequest request) {

        Cliente cliente = clienteRestMapper.toDomain(request);

        Cliente actualizado = clienteUseCase
                .actualizarCliente(clienteId, cliente);

        ClienteResponse response = clienteRestMapper.toResponse(actualizado);

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Cliente actualizado correctamente",
                        response
                )
        );
    }


    @GetMapping
    @Operation(
            summary = "Listar clientes",
            description = "Lista clientes paginados con búsqueda por nombre o documento."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Consulta realizada correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetros de paginación inválidos",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    public ResponseEntity<BaseResult<Pagina<ClienteResponse>>> listarClientes(
            @RequestParam(name = "filtro", defaultValue = "")
            @Size(max = 100, message = "El filtro no puede superar 100 caracteres")
            String filtro,

            @Parameter(description = "Número de página, comienza en 1", example = "1")
            @RequestParam(name = "page", defaultValue = "1")
            @Min(value = 1, message = "El número de página debe ser mayor o igual a 1")
            int numeroPagina,

            @Parameter(description = "Cantidad por página, entre 1 y 100", example = "10")
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "El tamaño debe ser al menos 1")
            @Max(value = 100, message = "El tamaño no puede superar 100")
            int tamanioPagina) {

        Pagina<Cliente> pagina = clienteUseCase.listarClientes(
                filtro,
                numeroPagina - 1,
                tamanioPagina
        );

        var clientes = pagina.contenido()
                .stream()
                .map(clienteRestMapper::toResponse)
                .toList();

        Pagina<ClienteResponse> response = new Pagina<>(
                clientes,
                pagina.numeroPagina() + 1,
                pagina.tamanioPagina(),
                pagina.totalElementos(),
                pagina.totalPaginas()
        );

        return ResponseEntity.ok(
                new BaseResult<>(
                        HttpStatus.OK.value(),
                        "Consulta de clientes realizada correctamente",
                        response
                )
        );
    }
}