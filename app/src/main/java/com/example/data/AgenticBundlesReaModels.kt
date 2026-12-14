package com.example.data

/**
 * Curated role-based bundles from sickn33/agentic-awesome-skills (docs/users/bundles.md)
 * paired with @reverse-engineer-anything (REA) evidence-led investigation playbooks.
 */

enum class ReaTargetKind(val label: String, val scopeHint: String) {
    WEB_ELECTRON_JS("Web / Electron / JS", "ASAR archives, transpiled JS bundles & client state"),
    PROTOCOL_API("HTTP / Protocol API", "Undocumented REST/gRPC/WebSocket payloads & headers"),
    NATIVE_FIRMWARE("Native / APK / Firmware", "Compiled ELF/DEX/Mach-O binaries & JNI bridges"),
    BROWSER_DOM_LIVE("Browser / Live Trace", "CDP network waterfalls, WASM modules & DOM hooks")
}

data class AgenticSkillBundleSpec(
    val id: String,
    val bundleName: String,
    val roleFocus: String,
    val skillCount: Int,
    val contextBudgetGain: String,
    val includedSkills: List<String>,
    val cliActivationCommand: String,
    val docUrl: String
)

data class ReaInvestigationPhase(
    val step: Int,
    val phaseTitle: String,
    val objective: String,
    val toolchain: List<String>,
    val deliverable: String
)

object AgenticBundlesReaCatalog {

    const val BUNDLES_DOC_URL =
        "https://github.com/sickn33/agentic-awesome-skills/blob/560b762c309d6b96315855d7968727d3bca7df20/docs/users/bundles.md"

    const val REA_UPSTREAM_URL = "https://github.com/morluto/rea"

    fun getCuratedBundles(): List<AgenticSkillBundleSpec> = listOf(
        AgenticSkillBundleSpec(
            id = "bundle_reverse_engineer",
            bundleName = "Reverse Engineer (@reverse-engineer-anything)",
            roleFocus = "Evidence-led static/dynamic artifact inspection, protocol decoding & clean-room reconstruction",
            skillCount = 12,
            contextBudgetGain = "-82% Context Bloat vs Full Catalog",
            includedSkills = listOf(
                "@reverse-engineer-anything",
                "@protocol-reverse-engineering",
                "@reverse-engineering",
                "@security-auditor",
                "@systematic-debugging"
            ),
            cliActivationCommand = "./scripts/activate-skills.sh --bundle security-engineer --tags reverse-engineer-anything,protocol",
            docUrl = BUNDLES_DOC_URL
        ),
        AgenticSkillBundleSpec(
            id = "bundle_core_quickstart",
            bundleName = "Core & Quickstart",
            roleFocus = "Minimal starter skill pack for Claude Code, Cursor, Codex & Gemini CLI",
            skillCount = 8,
            contextBudgetGain = "-88% Prompt Overhead",
            includedSkills = listOf(
                "@brainstorming",
                "@writing-plans",
                "@executing-plans",
                "@test-driven-development",
                "@verification-before-completion"
            ),
            cliActivationCommand = "./scripts/activate-skills.sh --category core --limit 8",
            docUrl = BUNDLES_DOC_URL
        ),
        AgenticSkillBundleSpec(
            id = "bundle_web_wizard",
            bundleName = "Web Wizard",
            roleFocus = "Frontend architecture, UI craft, accessibility audits & API integration",
            skillCount = 14,
            contextBudgetGain = "-74% Token Spend",
            includedSkills = listOf(
                "@frontend-design",
                "@react-patterns",
                "@nextjs-app-router-patterns",
                "@api-design-principles",
                "@playwright-testing"
            ),
            cliActivationCommand = "./scripts/activate-skills.sh --bundle web-wizard --tags ui,api",
            docUrl = BUNDLES_DOC_URL
        ),
        AgenticSkillBundleSpec(
            id = "bundle_security_engineer",
            bundleName = "Security Engineer",
            roleFocus = "Authorized code auditing, threat modeling, supply-chain checks & @reverse-engineer-anything",
            skillCount = 16,
            contextBudgetGain = "-76% Context Bloat",
            includedSkills = listOf(
                "@security-auditor",
                "@reverse-engineer-anything",
                "@threat-modeling",
                "@owasp-hardening",
                "@dependency-audit"
            ),
            cliActivationCommand = "./scripts/activate-skills.sh --bundle security-engineer --tags audit,rea",
            docUrl = BUNDLES_DOC_URL
        ),
        AgenticSkillBundleSpec(
            id = "bundle_oss_maintainer",
            bundleName = "OSS Maintainer",
            roleFocus = "PR triage, changelog automation, release verification & contributor ergonomics",
            skillCount = 10,
            contextBudgetGain = "-80% Context Bloat",
            includedSkills = listOf(
                "@pr-review-triage",
                "@release-engineering",
                "@changelog-synthesis",
                "@ci-pipeline-debugging",
                "@documentation-audit"
            ),
            cliActivationCommand = "./scripts/activate-skills.sh --bundle oss-maintainer --tags triage,release",
            docUrl = BUNDLES_DOC_URL
        )
    )

    fun getReaPhases(targetKind: ReaTargetKind): List<ReaInvestigationPhase> = when (targetKind) {
        ReaTargetKind.WEB_ELECTRON_JS -> listOf(
            ReaInvestigationPhase(1, "1. Scope & Bundle Unpack", "Verify authorization & extract ASAR/webpack chunks + source maps.", listOf("npx asar", "ast-grep", "file"), "Clean module manifest & entrypoints"),
            ReaInvestigationPhase(2, "2. Static CFG & State Map", "Trace IPC channels, preload bridges & Zod/TS state contracts.", listOf("ripgrep", "ts-morph", "Sourcemaps"), "Typed IPC + store architecture map"),
            ReaInvestigationPhase(3, "3. Dynamic Hook & Traffic", "Capture renderer <-> main messages & HTTP serialization shapes.", listOf("DevTools", "mitmproxy", "Playwright"), "Verified runtime trace log"),
            ReaInvestigationPhase(4, "4. Clean-Room Parity Spec", "Synthesize OpenAPI/Kotlin spec & regression test harness.", listOf("@reverse-engineer-anything", "OpenAPI 3.1"), "Reproducible spec + parity tests")
        )
        ReaTargetKind.PROTOCOL_API -> listOf(
            ReaInvestigationPhase(1, "1. Authorization & Capture Setup", "Scoped TLS inspection in test sandbox; isolate target hosts.", listOf("mitmproxy", "HAR Export", "curl"), "Redacted HAR & session boundary"),
            ReaInvestigationPhase(2, "2. Schema & Auth Fingerprinting", "Cluster endpoints, JWT/OAuth flows, pagination & protobuf/JSON.", listOf("jq", "grpcurl", "OpenInference"), "Endpoint inventory + header contract"),
            ReaInvestigationPhase(3, "3. Replay & Edge-Case Probe", "Verify rate limits, idempotency keys & error codes deterministically.", listOf("hurl", "k6", "httpie"), "Validated request/response matrix"),
            ReaInvestigationPhase(4, "4. Client SDK & Contract Output", "Generate typed Retrofit/Ktor interface & contract tests.", listOf("kotlinx.serialization", "OpenAPI"), "Zero-drift client schema")
        )
        ReaTargetKind.NATIVE_FIRMWARE -> listOf(
            ReaInvestigationPhase(1, "1. Binary Triage & Entropy", "Inspect headers, symbols, packed sections & manifest permissions.", listOf("readelf", "binwalk", "apktool"), "Binary layout & ABI inventory"),
            ReaInvestigationPhase(2, "2. Static Decompile", "Lift target functions & JNI call graphs with grounded symbols.", listOf("Ghidra", "Hopper", "jadx"), "Annotated call graph & struct map"),
            ReaInvestigationPhase(3, "3. Dynamic Instrumentation", "Trace authorized sandbox runtime args, registers & syscall paths.", listOf("Frida", "GDB", "angr"), "Runtime invariant trace"),
            ReaInvestigationPhase(4, "4. Evidence-Backed Report", "Document byte offsets, memory contracts & clean implementation notes.", listOf("@reverse-engineer-anything", "Markdown"), "Offset-cited technical spec")
        )
        ReaTargetKind.BROWSER_DOM_LIVE -> listOf(
            ReaInvestigationPhase(1, "1. Surface & Bundle Inventory", "Catalog WASM/Worker threads, Storage & IndexedDB schemas.", listOf("Chrome CDP", "DevTools", "Wasm2Wat"), "Browser runtime surface map"),
            ReaInvestigationPhase(2, "2. Execution & Event Hooks", "Trace WebSocket/Fetch interceptors & UI state transitions.", listOf("Playwright", "CDP", "HarAnalyzer"), "Event-to-network correlation log"),
            ReaInvestigationPhase(3, "3. Payload & WASM Decode", "Isolate encoding routines, worker messages & hydration contracts.", listOf("wasm-tools", "AST Walk"), "Decoded payload transformation spec"),
            ReaInvestigationPhase(4, "4. Reproducible Workflow Export", "Export clean automation adapter & verification assertions.", listOf("@reverse-engineer-anything", "Test Suite"), "Verified integration playbook")
        )
    }

    fun buildBundleAndReaPrompt(
        bundle: AgenticSkillBundleSpec,
        targetKind: ReaTargetKind,
        targetArtifact: String
    ): String {
        val cleanTarget = targetArtifact.trim().ifBlank { "authorized-target-artifact" }
        val phases = getReaPhases(targetKind).joinToString(" -> ") { it.phaseTitle }
        return buildString {
            appendLine("# Activate Role Bundle (${bundle.bundleName})")
            appendLine("# Source: ${bundle.docUrl}")
            appendLine(bundle.cliActivationCommand)
            appendLine()
            appendLine("Use @reverse-engineer-anything on authorized target: $cleanTarget")
            appendLine("Mode: ${targetKind.label} (${targetKind.scopeHint})")
            appendLine("Active Skills: ${bundle.includedSkills.joinToString(", ")}")
            appendLine("Evidence Pipeline: $phases")
            append("Constraint: Cite exact file offsets, symbols, and observed traces; never fabricate unverified APIs.")
        }
    }
}
