package com.syd.qcpocket.maluku.data

data class ProjectLocation(
    val id: String,
    val name: String,
    val address: String
)

data class ProjectMetadata(
    val projectName: String,
    val budgetYear: String,
    val contractType: String,
    val paguRp: Long,
    val hpsRp: Long,
    val durationDays: Int,
    val maintenanceMonths: Int,
    val tkdnMinPercent: Int,
    val satker: String,
    val ppkName: String,
    val kasatkerName: String,
    val kakDate: String,
    val locations: List<ProjectLocation>,
    val coverageGaps: List<String>
)

data class QcModule(
    val id: String,
    val division: String,
    val code: String,
    val title: String,
    val reference: String,
    val summary: String,
    val keyParams: List<String>,
    val standards: List<String>,
    val qcChecks: List<String>,
    val rfiRefs: List<String>
)

data class TechnicalTable(
    val id: String,
    val title: String,
    val source: String,
    val headers: List<String>,
    val rows: List<List<String>>
)

data class RfiConflict(
    val id: String,
    val division: String,
    val severity: String,
    val location: String,
    val issue: String,
    val recommendation: String,
    val pic: String
)

data class GlossaryItem(
    val term: String,
    val def: String
)

data class RksDatabase(
    val metadata: ProjectMetadata,
    val modules: List<QcModule>,
    val tables: List<TechnicalTable>,
    val rfis: List<RfiConflict>,
    val glossary: List<GlossaryItem>
)
