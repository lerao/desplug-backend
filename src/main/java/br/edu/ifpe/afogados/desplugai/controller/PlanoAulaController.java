package br.edu.ifpe.afogados.desplugai.controller;

import br.edu.ifpe.afogados.desplugai.dto.*;
import br.edu.ifpe.afogados.desplugai.service.ContextoAdaptacaoIAService;
import br.edu.ifpe.afogados.desplugai.dto.ApiResponseDTO;
import br.edu.ifpe.afogados.desplugai.dto.PlanoAulaDTO;
import br.edu.ifpe.afogados.desplugai.dto.PlanoAulaFiltroDTO;
import br.edu.ifpe.afogados.desplugai.entity.PlanoAula;
import br.edu.ifpe.afogados.desplugai.service.PlanoAulaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/plano-aula")
@Tag(
        name = "Planos de Aula",
        description = "Operações relacionadas ao gerenciamento de planos de aula."
)
public class PlanoAulaController {

    private final PlanoAulaService planoAulaService;
    private final ContextoAdaptacaoIAService contextoAdaptacaoIAService;

    public PlanoAulaController(PlanoAulaService planoAulaService, ContextoAdaptacaoIAService contextoAdaptacaoIAService) {
        this.planoAulaService = planoAulaService;
        this.contextoAdaptacaoIAService = contextoAdaptacaoIAService;
    }

    @PostMapping
    @Operation(
            summary = "Criar plano de aula",
            description = "Cria um novo plano de aula no sistema."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Plano de aula criado com sucesso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PlanoAulaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou falha na validação.",
                    content = @Content
            )
    })
    public ResponseEntity<PlanoAulaDTO> salvarPlanoAula(
            @Parameter(
                    description = "Imagem de capa do plano de aula. Parâmetro opcional.",
                    schema = @Schema(type = "string", format = "binary")
            )
            @RequestPart(value = "imagemCapa", required = false)
            MultipartFile imagemCapa,

            @Parameter(
                    description = "Dados do plano de aula.",
                    required = true
            )
            @RequestPart(value = "dto")
            @Valid PlanoAulaDTO dto
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(planoAulaService.salvarPlanoAula(imagemCapa, dto));
    }

    @GetMapping
    @Operation(
            summary = "Listar planos de aula",
            description = "Retorna todos os planos de aula cadastrados no sistema."
    )
    @ApiResponse(
            responseCode = "200",
            description = """
                    Retorna uma lista paginada de planos de aula
                    """,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Page.class)
            )
    )
    public ResponseEntity<Page<PlanoAulaDTO>> listarPlanosAula(
            @ParameterObject
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(planoAulaService.listarPlanosAula(pageable));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar plano de aula por ID",
            description = "Retorna um plano de aula específico a partir do seu identificador."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Plano de aula encontrado com sucesso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PlanoAulaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Plano de aula não encontrado.",
                    content = @Content
            )
    })
    public ResponseEntity<PlanoAulaDTO> buscarPlanoAula(
            @Parameter(
                    description = "Identificador do plano de aula",
                    example = "1",
                    required = true
            )
            @PathVariable Long id
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(planoAulaService.buscarPlanoAula(id));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Atualizar plano de aula",
            description = "Atualiza os dados de um plano de aula existente."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Plano de aula atualizado com sucesso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PlanoAulaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou falha na validação.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Plano de aula não encontrado.",
                    content = @Content
            )
    })
    public ResponseEntity<PlanoAulaDTO> atualizarPlanoAula(
            @Parameter(
                    description = "Identificador do plano de aula.",
                    example = "1",
                    required = true
            )
            @PathVariable Long id,

            @Parameter(
                    description = "Imagem de capa do plano de aula. Parâmetro opcional.",
                    schema = @Schema(type = "string", format = "binary")
            )
            @RequestPart(value = "imagemCapa", required = false)
            MultipartFile imagemCapa,

            @Parameter(
                    description = "Dados do plano de aula.",
                    required = true
            )
            @RequestPart(value = "dto")
            @Valid PlanoAulaDTO dto
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(planoAulaService.atualizarPlanoAula(id, imagemCapa, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Excluir plano de aula",
            description = "Exclui um plano de aula existente do sistema."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Plano de aula excluído com sucesso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Plano de aula não encontrado.",
                    content = @Content
            )
    })
    public ResponseEntity<ApiResponseDTO> deletarPlanoAula(
            @Parameter(
                    description = "Identificador do plano de aula.",
                    example = "1",
                    required = true
            )
            @PathVariable Long id
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(planoAulaService.deletarPlanoAula(id));
    }

    @GetMapping("/usuario/{id}")
    @Operation(
            summary = "Listar planos de aula por autor",
            description = "Retorna todos os planos de aula criados por um usuário (autor) específico."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Planos de aula retornados com sucesso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Page.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Autor não encontrado.",
                    content = @Content
            )
    })
    public ResponseEntity<Page<PlanoAulaDTO>> listarPlanosAulaAutor(
            @Parameter(
                    description = "Identificador do usuário (autor).",
                    example = "1",
                    required = true
            )
            @PathVariable("id") Long autorId,

            @ParameterObject
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(planoAulaService.listarPlanosAulaAutor(autorId, pageable));
    }

    @GetMapping("/pesquisar")
    @Operation(
            summary = "Listar planos planos de aula a partir de filtros",
            description = "Retorna todos os planos de aula que atendam aos filtros correspondentes"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = """
                    Retorna uma lista paginada de planos de aula,
                    permitindo combinar diferentes filtros na mesma requisição.
        
                    Todos os filtros são opcionais.
        
                    A paginação utiliza índices iniciados em zero.
                    Caso não sejam informados, serão utilizados os seguintes padrões:
                    - page: 0
                    - size: 10
                    - sort: dataCriacao,desc
        
                    Os filtros informados são combinados utilizando AND.
                    """,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Page.class)
                    )
            )
    })
    public ResponseEntity<Page<PlanoAulaDTO>> buscaFiltrada(
            @ParameterObject
            @ModelAttribute
            PlanoAulaFiltroDTO filtros,

            @ParameterObject
            @PageableDefault(size = 10) Pageable pageable
    ) {

        return ResponseEntity.ok(
                planoAulaService.listarPlanosAulaFiltrados(filtros, pageable)
        );
    }

    @PostMapping("/{idPlanoBase}/adaptar")
    @Operation(
            summary = "Adaptar um plano de aula",
            description = "Gera um plano adaptado com IA com base em um já existente."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Plano de aula adaptado com sucesso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PlanoAulaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou falha na validação.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Plano de aula base não encontrado.",
                    content = @Content
            )
    })
    public ResponseEntity<PlanoAulaDTO> gerarAdaptacaoIA(
            @Parameter(
                    description = "Identificador do plano de aula base.",
                    example = "1",
                    required = true
            )
            @PathVariable Long idPlanoBase,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Critérios da adaptação do plano.",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AdaptacaoPlanoInput.class)
                    )
            )
            @RequestBody @Valid AdaptacaoPlanoInput adaptacaoPlanoInput,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long idUsuario = Long.valueOf(jwt.getSubject());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(contextoAdaptacaoIAService.gerarAdaptacaoIA(idPlanoBase, adaptacaoPlanoInput, idUsuario));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Map<String, Object>> gerarDownload(@PathVariable Long id) {
        Map<String, Object> retorno = new HashMap<>();
        retorno.put("idPlano", id);
        retorno.put("urlDownload", planoAulaService.gerarDownload(id));

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(retorno);
    }
}
