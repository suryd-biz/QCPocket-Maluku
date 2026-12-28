package com.syd.qcpocket.maluku.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class RksRepository(private val context: Context) {

    @Volatile
    private var cachedDb: RksDatabase? = null

    fun loadDatabase(): RksDatabase {
        cachedDb?.let { return it }
        synchronized(this) {
            cachedDb?.let { return it }
            val jsonText = context.assets.open("rks_sr_maluku_master_db.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parse(JSONObject(jsonText))
            cachedDb = parsed
            return parsed
        }
    }

    private fun JSONArray.toStringList(): List<String> {
        val result = ArrayList<String>(length())
        for (i in 0 until length()) {
            result.add(optString(i, ""))
        }
        return result
    }

    private fun parse(root: JSONObject): RksDatabase {
        val metaObj = root.getJSONObject("metadata")
        val ownerObj = metaObj.getJSONObject("owner")
        val locArr = metaObj.getJSONArray("locations")
        val locations = (0 until locArr.length()).map { i ->
            val o = locArr.getJSONObject(i)
            ProjectLocation(
                id = o.optString("id"),
                name = o.optString("name"),
                address = o.optString("address")
            )
        }
        val gaps = metaObj.optJSONObject("source_document")
            ?.optJSONArray("coverage_gaps_disclosed")
            ?.toStringList() ?: emptyList()

        val metadata = ProjectMetadata(
            projectName = metaObj.optString("project_name"),
            budgetYear = metaObj.optString("budget_year"),
            contractType = metaObj.optString("contract_type"),
            paguRp = metaObj.optLong("pagu_rp"),
            hpsRp = metaObj.optLong("hps_rp"),
            durationDays = metaObj.optInt("duration_days"),
            maintenanceMonths = metaObj.optInt("maintenance_period_months_min"),
            tkdnMinPercent = metaObj.optInt("tkdn_min_percent"),
            satker = ownerObj.optString("satker"),
            ppkName = ownerObj.optString("ppk_name"),
            kasatkerName = ownerObj.optString("kasatker_name"),
            kakDate = ownerObj.optString("kak_date"),
            locations = locations,
            coverageGaps = gaps
        )

        val modArr = root.getJSONArray("modules")
        val modules = (0 until modArr.length()).map { i ->
            val o = modArr.getJSONObject(i)
            QcModule(
                id = o.optString("id"),
                division = o.optString("division"),
                code = o.optString("code"),
                title = o.optString("title"),
                reference = o.optString("reference"),
                summary = o.optString("summary"),
                keyParams = o.optJSONArray("key_params")?.toStringList() ?: emptyList(),
                standards = o.optJSONArray("standards")?.toStringList() ?: emptyList(),
                qcChecks = o.optJSONArray("qc_checks")?.toStringList() ?: emptyList(),
                rfiRefs = o.optJSONArray("rfi_refs")?.toStringList() ?: emptyList()
            )
        }

        val tblArr = root.getJSONArray("technical_tables")
        val tables = (0 until tblArr.length()).map { i ->
            val o = tblArr.getJSONObject(i)
            val rowsArr = o.getJSONArray("rows")
            val rows = (0 until rowsArr.length()).map { rIdx ->
                rowsArr.getJSONArray(rIdx).toStringList()
            }
            TechnicalTable(
                id = o.optString("id"),
                title = o.optString("title"),
                source = o.optString("source"),
                headers = o.optJSONArray("headers")?.toStringList() ?: emptyList(),
                rows = rows
            )
        }

        val rfiArr = root.getJSONArray("rfi_conflicts")
        val rfis = (0 until rfiArr.length()).map { i ->
            val o = rfiArr.getJSONObject(i)
            RfiConflict(
                id = o.optString("id"),
                division = o.optString("division"),
                severity = o.optString("severity"),
                location = o.optString("location"),
                issue = o.optString("issue"),
                recommendation = o.optString("recommendation"),
                pic = o.optString("pic")
            )
        }

        val gloArr = root.getJSONArray("glossary")
        val glossary = (0 until gloArr.length()).map { i ->
            val o = gloArr.getJSONObject(i)
            GlossaryItem(
                term = o.optString("term"),
                def = o.optString("def")
            )
        }

        return RksDatabase(metadata, modules, tables, rfis, glossary)
    }
}
