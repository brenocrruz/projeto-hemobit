package com.hemobit.hemobit.arquitetura;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import java.util.Arrays;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleName;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameStartingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@AnalyzeClasses(packages = "com.hemobit.hemobit", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaTest {

    private static final String RAIZ = "com.hemobit.hemobit.";

    private static String[] pacotesDe(String... contextos) {
        return Arrays.stream(contextos).map(c -> RAIZ + c + "..").toArray(String[]::new);
    }

    private static ArchRule contextoNaoDependeDe(String contexto, String... proibidos) {
        return noClasses()
                .that().resideInAPackage(RAIZ + contexto + "..")
                .should().dependOnClassesThat().resideInAnyPackage(pacotesDe(proibidos));
    }

    private static final DescribedPredicate<JavaClass> CONTROLLERS_COM_ACESSO_LEGADO_AOS_DADOS =
            simpleNameStartingWith("EstoqueOpcoesController")
                    .or(simpleNameStartingWith("RotaApiController"))
                    .or(simpleNameStartingWith("DashboardContagensController"))
                    .or(simpleNameStartingWith("IndicadoresController"));

    @ArchTest
    static final ArchRule camadasRespeitamADirecaoDasDependencias = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("Apresentacao").definedBy("..apresentacao..")
            .layer("Aplicacao").definedBy("..negocio.aplicacao..")
            .layer("Dominio").definedBy("..negocio.dominio..")
            .layer("Dados").definedBy("..dados..")
            .whereLayer("Apresentacao").mayNotBeAccessedByAnyLayer()
            .whereLayer("Aplicacao").mayOnlyBeAccessedByLayers("Apresentacao")
            .whereLayer("Dados").mayOnlyBeAccessedByLayers("Aplicacao", "Apresentacao")
            .whereLayer("Dominio").mayOnlyBeAccessedByLayers("Apresentacao", "Aplicacao", "Dados");

    @ArchTest
    static final ArchRule dominioNaoConheceSpringNemOutrasCamadas = noClasses()
            .that().resideInAPackage("..negocio.dominio..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "..apresentacao..", "..negocio.aplicacao..", "..dados..");

    @ArchTest
    static final ArchRule apresentacaoSoUsaDadosNosControllersLegados = noClasses()
            .that().resideInAPackage("..apresentacao..")
            .and(DescribedPredicate.not(CONTROLLERS_COM_ACESSO_LEGADO_AOS_DADOS))
            .should().dependOnClassesThat().resideInAPackage("..dados..");

    @ArchTest
    static final ArchRule compartilhadoNaoDependeDeNenhumContexto = contextoNaoDependeDe(
            "compartilhado", "estoque", "requisicao", "expedicao", "captacao", "indicadores");

    @ArchTest
    static final ArchRule captacaoSoDependeDoCompartilhado = contextoNaoDependeDe(
            "captacao", "estoque", "requisicao", "expedicao", "indicadores");

    @ArchTest
    static final ArchRule expedicaoSoDependeDoCompartilhado = contextoNaoDependeDe(
            "expedicao", "estoque", "requisicao", "captacao", "indicadores");

    @ArchTest
    static final ArchRule requisicaoSoDependeDeEstoqueECompartilhado = contextoNaoDependeDe(
            "requisicao", "expedicao", "captacao", "indicadores");

    @ArchTest
    static final ArchRule estoqueNaoDependeDeExpedicaoNemIndicadores = contextoNaoDependeDe(
            "estoque", "expedicao", "indicadores");

    @ArchTest
    static final ArchRule estoqueSoConheceARequisicaoPelaReservaDaBolsa = noClasses()
            .that().resideInAPackage(RAIZ + "estoque..")
            .and(DescribedPredicate.not(simpleName("Hemocomponente")))
            .should().dependOnClassesThat().resideInAPackage(RAIZ + "requisicao..");

    @ArchTest
    static final ArchRule ninguemDependeDeIndicadores = noClasses()
            .that().resideOutsideOfPackage(RAIZ + "indicadores..")
            .should().dependOnClassesThat().resideInAPackage(RAIZ + "indicadores..");
}
