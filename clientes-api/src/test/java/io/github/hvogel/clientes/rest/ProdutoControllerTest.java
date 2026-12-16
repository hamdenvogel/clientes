package io.github.hvogel.clientes.rest;

import io.github.hvogel.clientes.model.entity.Produto;
import io.github.hvogel.clientes.rest.dto.ProdutoDTO;
import io.github.hvogel.clientes.service.NatalinosCardapioService;
import io.github.hvogel.clientes.service.PadariaCardapioService;
import io.github.hvogel.clientes.service.ProdutoImagemService;
import io.github.hvogel.clientes.service.ProdutoService;
import io.github.hvogel.clientes.service.TotalProdutosService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import io.github.hvogel.clientes.test.base.BaseControllerTest;

@WebMvcTest(ProdutoController.class)
@WithMockUser
@AutoConfigureMockMvc(addFilters = false)
class ProdutoControllerTest extends BaseControllerTest {

        @MockBean
        private ProdutoService produtoService;

        @MockBean
        private TotalProdutosService totalProdutosService;

        @MockBean
        private ProdutoImagemService produtoImagemService;

        @MockBean
        private PadariaCardapioService padariaCardapioService;

        @MockBean
        private NatalinosCardapioService natalinosCardapioService;

        @Test
        void testSalvar() throws Exception {
                ProdutoDTO dto = new ProdutoDTO();
                dto.setDescricao("Produto Teste");
                dto.setCategoria("Pizza");
                dto.setTamanho("G");
                dto.setSabor("Calabresa");
                dto.setPreco(new BigDecimal("10.00"));
                dto.setEstoque(5);

                when(produtoService.salvar(any(Produto.class))).thenReturn(new Produto());

                mockMvc.perform(post("/api/produtos")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isCreated());
        }

        @Test
        void testSalvar_ComTodosCamposVendas() throws Exception {
                ProdutoDTO dto = new ProdutoDTO();
                dto.setDescricao("Refrigerante Cola");
                dto.setCategoria("Bebida");
                dto.setTamanho("2L");
                dto.setSabor("Cola");
                dto.setPreco(new BigDecimal("12.50"));
                dto.setEstoque(30);

                Produto salvo = new Produto();
                salvo.setId(10);
                when(produtoService.salvar(any(Produto.class))).thenAnswer(invocation -> {
                        Produto p = invocation.getArgument(0);
                        p.setId(10);
                        return p;
                });

                mockMvc.perform(post("/api/produtos")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(10))
                                .andExpect(jsonPath("$.descricao").value("Refrigerante Cola"))
                                .andExpect(jsonPath("$.categoria").value("Bebida"))
                                .andExpect(jsonPath("$.tamanho").value("2L"))
                                .andExpect(jsonPath("$.sabor").value("Cola"))
                                .andExpect(jsonPath("$.estoque").value(30));
        }

        @Test
        void testObterTodos() throws Exception {
                when(produtoService.obterTodos()).thenReturn(Collections.emptyList());

                mockMvc.perform(get("/api/produtos")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk());
        }

        @Test
        void testAtualizar() throws Exception {
                ProdutoDTO dto = new ProdutoDTO();
                dto.setDescricao("Produto Atualizado");
                dto.setCategoria("Pizza");
                dto.setTamanho("M");
                dto.setSabor("Mussarela");
                dto.setPreco(new BigDecimal("20.00"));
                dto.setEstoque(8);
                dto.setId(1);

                Produto produto = new Produto();
                produto.setId(1);

                when(produtoService.obterPorId(1)).thenReturn(Optional.of(produto));
                when(produtoService.atualizar(any(Produto.class))).thenReturn(produto);

                mockMvc.perform(put("/api/produtos/1")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mensagem").value("Produto atualizado com sucesso."));
        }

        @Test
        void testDeletar() throws Exception {
                Produto produto = new Produto();
                produto.setId(1);
                when(produtoService.obterPorId(1)).thenReturn(Optional.of(produto));

                mockMvc.perform(delete("/api/produtos/1")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testObterPorId() throws Exception {
                Produto produto = new Produto();
                produto.setId(1);
                when(produtoService.obterPorId(1)).thenReturn(Optional.of(produto));

                mockMvc.perform(get("/api/produtos/1")
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1));
        }

        @Test
        void testObterTotalProdutos() throws Exception {
                when(totalProdutosService.obterTotalProdutos()).thenReturn(100L);

                mockMvc.perform(get("/api/produtos/totalProdutos")
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.totalProdutos").value(100));
        }

        @Test
        void testSpecification() throws Exception {
                when(produtoService.executaCriteria(any(), any()))
                                .thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(post("/api/produtos/pesquisa-avancada-criteria")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("[]"))
                                .andExpect(status().isOk());
        }

        @Test
        void testSalvar_Exception() throws Exception {
                ProdutoDTO dto = new ProdutoDTO();
                dto.setDescricao("Produto Erro");
                dto.setPreco(new BigDecimal("10.00"));

                when(produtoService.salvar(any(Produto.class)))
                                .thenThrow(new io.github.hvogel.clientes.exception.RegraNegocioException(
                                                "Erro salvar"));

                mockMvc.perform(post("/api/produtos")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void testAtualizar_Exception() throws Exception {
                ProdutoDTO dto = new ProdutoDTO();
                dto.setId(1);
                dto.setDescricao("Produto Erro");
                dto.setPreco(new BigDecimal("10.00"));

                Produto produto = new Produto();
                produto.setId(1);
                when(produtoService.obterPorId(1)).thenReturn(Optional.of(produto));
                when(produtoService.atualizar(any(Produto.class)))
                                .thenThrow(new io.github.hvogel.clientes.exception.RegraNegocioException(
                                                "Erro atualizar"));

                mockMvc.perform(put("/api/produtos/1")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void testAtualizar_NotFound() throws Exception {
                ProdutoDTO dto = new ProdutoDTO();
                dto.setId(1);
                dto.setDescricao("Produto");
                dto.setPreco(new BigDecimal("10.00"));

                when(produtoService.obterPorId(1)).thenReturn(Optional.empty());

                mockMvc.perform(put("/api/produtos/1")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isNotFound());
        }

        @Test
        void testDeletar_NotFound() throws Exception {
                when(produtoService.obterPorId(1)).thenReturn(Optional.empty());

                mockMvc.perform(delete("/api/produtos/1")
                                .with(csrf()))
                                .andExpect(status().isBadRequest()); // Controller returns BAD_REQUEST for delete not
                                                                     // found
        }

        @Test
        void testList() throws Exception {
                when(produtoService.recuperarTodos(any())).thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testList_DescricaoECategoria() throws Exception {
                when(produtoService.pesquisar(any(), any(), any(), any(), any(), any()))
                                .thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .param("descricao", "Pizza")
                                .param("categoria", "Salgada")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testList_SomenteCategoria() throws Exception {
                when(produtoService.pesquisar(any(), any(), any(), any(), any(), any()))
                                .thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .param("categoria", "Bebida")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testList_FiltrosCompletos() throws Exception {
                when(produtoService.pesquisar(any(), any(), any(), any(), any(), any()))
                                .thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .param("descricao", "Croissant")
                                .param("categoria", "Folhados")
                                .param("sabor", "Chocolate")
                                .param("tamanho", "UN")
                                .param("lancamento", "true")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testList_ComplexSort() throws Exception {
                when(produtoService.recuperarTodos(any())).thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .param("sort", "descricao,desc")
                                .param("sort", "preco,asc")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testSpecification_ComplexSort() throws Exception {
                when(produtoService.executaCriteria(any(), any()))
                                .thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(post("/api/produtos/pesquisa-avancada-criteria")
                                .param("sort", "descricao,desc")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("[]"))
                                .andExpect(status().isOk());
        }

        @Test
        void testSpecification_SplitSort() throws Exception {
                // Test sort passed as separate parameters (missing branch line 167)
                // sort=descricao&sort=asc -> ["descricao", "asc"]
                when(produtoService.executaCriteria(any(), any()))
                                .thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(post("/api/produtos/pesquisa-avancada-criteria")
                                .param("sort", "descricao")
                                .param("sort", "asc")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("[]"))
                                .andExpect(status().isOk());
        }

        @Test
        void testSpecification_SplitSort_Desc() throws Exception {
                when(produtoService.executaCriteria(any(), any()))
                                .thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(post("/api/produtos/pesquisa-avancada-criteria")
                                .param("sort", "descricao")
                                .param("sort", "desc")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("[]"))
                                .andExpect(status().isOk());
        }

        @Test
        void testList_SplitSort() throws Exception {
                // Test sort passed as separate parameters (missing branch line 207)
                when(produtoService.recuperarTodos(any())).thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .param("sort", "descricao")
                                .param("sort", "asc")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testList_SplitSort_Desc() throws Exception {
                when(produtoService.recuperarTodos(any())).thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .param("sort", "descricao")
                                .param("sort", "desc")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testList_Descricao() throws Exception {
                when(produtoService.pesquisar(any(), any(), any(), any(), any(), any()))
                                .thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .param("descricao", "Teste")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testDeletar_MensagemSucesso() throws Exception {
                Produto produto = new Produto();
                produto.setId(1);
                when(produtoService.obterPorId(1)).thenReturn(Optional.of(produto));

                mockMvc.perform(delete("/api/produtos/1")
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.mensagem").value("Produto deletado com sucesso."));
        }

        @Test
        void testObterPorId_NotFound() throws Exception {
                when(produtoService.obterPorId(999)).thenReturn(Optional.empty());

                mockMvc.perform(get("/api/produtos/999")
                                .with(csrf()))
                                .andExpect(status().isNotFound());
        }

        @Test
        void testList_EmptyDescricao() throws Exception {
                // Test filtering by empty description, should fallback to recuperarTodos
                when(produtoService.recuperarTodos(any())).thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .param("descricao", "")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testList_SingleSortParam() throws Exception {
                // Test sort format: ?sort=descricao (sort array = ["descricao"])
                // Should default to ASC and not throw IndexOutOfBounds
                when(produtoService.recuperarTodos(any())).thenReturn(org.springframework.data.domain.Page.empty());

                mockMvc.perform(get("/api/produtos/pesquisa-avancada")
                                .param("sort", "descricao")
                                .with(csrf()))
                                .andExpect(status().isOk());
        }

        @Test
        void testEnriquecerCardapio() throws Exception {
                io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO resultado =
                                io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO.builder()
                                                .solicitados(5)
                                                .inseridos(5)
                                                .restantesNoCatalogo(10)
                                                .descricoes(java.util.List.of("Pizza calabresa"))
                                                .mensagem("Cardápio enriquecido com 5 produto(s).")
                                                .build();
                when(padariaCardapioService.enriquecer(5, false)).thenReturn(resultado);

                mockMvc.perform(post("/api/produtos/enriquecer-cardapio")
                                .param("quantidade", "5")
                                .param("atualizarImagens", "false")
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.inseridos").value(5))
                                .andExpect(jsonPath("$.solicitados").value(5))
                                .andExpect(jsonPath("$.mensagem").value("Cardápio enriquecido com 5 produto(s)."));
        }

        @Test
        void testEnriquecerCardapio_QuantidadeDefault() throws Exception {
                io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO resultado =
                                io.github.hvogel.clientes.rest.dto.PadariaEnriquecerResultadoDTO.builder()
                                                .solicitados(10)
                                                .inseridos(0)
                                                .mensagem("Nenhum produto novo para inserir: o cardápio já está completo.")
                                                .build();
                when(padariaCardapioService.enriquecer(10, false)).thenReturn(resultado);

                mockMvc.perform(post("/api/produtos/enriquecer-cardapio")
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.inseridos").value(0));
        }

        @Test
        void testSalvar_ComLancamento() throws Exception {
                ProdutoDTO dto = new ProdutoDTO();
                dto.setDescricao("Mini pizza mussarela");
                dto.setCategoria("Pizzas");
                dto.setTamanho("UN");
                dto.setSabor("Mussarela");
                dto.setPreco(new BigDecimal("10.90"));
                dto.setEstoque(48);
                dto.setLancamento(true);

                when(produtoService.salvar(any(Produto.class))).thenAnswer(invocation -> {
                        Produto p = invocation.getArgument(0);
                        p.setId(22);
                        return p;
                });

                mockMvc.perform(post("/api/produtos")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(22))
                                .andExpect(jsonPath("$.lancamento").value(true));
        }
}
