package com.caixaverso.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@DisplayName("SimulationResource — Testes de Integracao HTTP")
class SimulationResourceTest {

    // ── POST /simulations — Cenario feliz ─────────────────────────────────────

    @Test
    @DisplayName("POST 201: payload completo com 12 meses")
    void postDeveCriarSimulacaoERetornar201() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "valorInicial": 1000,
                    "taxaJurosMensal": 1.5,
                    "prazoMeses": 12
                }
                """)
        .when().post("/simulations")
        .then()
            .statusCode(201)
            .body("id",               notNullValue())
            .body("valorInicial",     equalTo(1000.0f))
            .body("valorTotalFinal",  notNullValue())
            .body("valorTotalJuros",  notNullValue())
            .body("steps.size()",     is(12))
            .body("steps[0].mes",          is(1))
            .body("steps[0].saldoInicial", equalTo(1000.0f))
            .body("steps[0].juros",        equalTo(15.0f))
            .body("steps[0].saldoFinal",   equalTo(1015.0f));
    }

    @Test
    @DisplayName("POST 201: prazo de 1 mes deve gerar 1 step")
    void postComUmMesDeveGerarUmStep() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "valorInicial": 2000,
                    "taxaJurosMensal": 3.0,
                    "prazoMeses": 1
                }
                """)
        .when().post("/simulations")
        .then()
            .statusCode(201)
            .body("steps.size()",    is(1))
            .body("steps[0].juros", equalTo(60.0f))
            .body("valorTotalFinal", equalTo(2060.0f));
    }

    @Test
    @DisplayName("POST 201: simulacao deve ser consultavel pelo ID retornado")
    void postDevePermitirConsultaPorId() {
        String id = given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "valorInicial": 5000,
                    "taxaJurosMensal": 2.0,
                    "prazoMeses": 6
                }
                """)
        .when().post("/simulations")
        .then()
            .statusCode(201)
            .extract().path("id");

        given()
        .when().get("/simulations/" + id)
        .then()
            .statusCode(200)
            .body("id",           is(id))
            .body("prazoMeses",   is(6))
            .body("steps.size()", is(6));
    }

    // ── POST /simulations — Validacoes (400) ──────────────────────────────────

    @Test
    @DisplayName("POST 400: sem valorInicial")
    void postSemValorInicialDeveRetornar400() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "taxaJurosMensal": 1.5,
                    "prazoMeses": 12
                }
                """)
        .when().post("/simulations")
        .then().statusCode(400);
    }

    @Test
    @DisplayName("POST 400: sem taxaJurosMensal")
    void postSemTaxaDeveRetornar400() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "valorInicial": 1000,
                    "prazoMeses": 12
                }
                """)
        .when().post("/simulations")
        .then().statusCode(400);
    }

    @Test
    @DisplayName("POST 400: prazoMeses = 0")
    void postComPrazoZeroDeveRetornar400() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "valorInicial": 1000,
                    "taxaJurosMensal": 1.5,
                    "prazoMeses": 0
                }
                """)
        .when().post("/simulations")
        .then().statusCode(400);
    }

    @Test
    @DisplayName("POST 400: valorInicial = 0")
    void postComValorZeroDeveRetornar400() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "valorInicial": 0,
                    "taxaJurosMensal": 1.5,
                    "prazoMeses": 12
                }
                """)
        .when().post("/simulations")
        .then().statusCode(400);
    }

    @Test
    @DisplayName("POST 400: body vazio")
    void postComBodyVazioDeveRetornar400() {
        given()
            .contentType(ContentType.JSON)
            .body("{}")
        .when().post("/simulations")
        .then().statusCode(400);
    }

    @Test
    @DisplayName("POST 400: taxaJurosMensal = 0")
    void postComTaxaZeroDeveRetornar400() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "valorInicial": 1000,
                    "taxaJurosMensal": 0,
                    "prazoMeses": 12
                }
                """)
        .when().post("/simulations")
        .then().statusCode(400);
    }

    // ── GET /simulations/{id} ─────────────────────────────────────────────────

    @Test
    @DisplayName("GET 404: UUID inexistente")
    void getComIdInexistenteDeveRetornar404() {
        given()
        .when().get("/simulations/00000000-0000-0000-0000-000000000000")
        .then().statusCode(404);
    }

    @Test
    @DisplayName("GET 200: retorna todos os campos da simulacao")
    void getDeveRetornarSimulacaoCompleta() {
        String id = given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "valorInicial": 10000,
                    "taxaJurosMensal": 1.0,
                    "prazoMeses": 3
                }
                """)
        .when().post("/simulations")
        .then().statusCode(201)
        .extract().path("id");

        given()
        .when().get("/simulations/" + id)
        .then()
            .statusCode(200)
            .body("id",              is(id))
            .body("valorInicial",    equalTo(10000.0f))
            .body("taxaJurosMensal", equalTo(1.0f))
            .body("prazoMeses",      is(3))
            .body("valorTotalFinal", notNullValue())
            .body("valorTotalJuros", notNullValue())
            .body("steps.size()",    is(3))
            // mes 1: 10000 * 1% = 100.00
            .body("steps[0].juros",  equalTo(100.0f));
    }

    @Test
    @DisplayName("GET 200: steps devem estar ordenados por mes crescente")
    void getStepsDevemEstarOrdenados() {
        String id = given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "valorInicial": 1000,
                    "taxaJurosMensal": 1.0,
                    "prazoMeses": 5
                }
                """)
        .when().post("/simulations")
        .then().statusCode(201)
        .extract().path("id");

        given()
        .when().get("/simulations/" + id)
        .then()
            .statusCode(200)
            .body("steps[0].mes", is(1))
            .body("steps[1].mes", is(2))
            .body("steps[2].mes", is(3))
            .body("steps[3].mes", is(4))
            .body("steps[4].mes", is(5));
    }
}
