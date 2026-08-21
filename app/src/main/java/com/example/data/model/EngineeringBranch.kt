package com.example.data.model

data class CoursePreset(
    val code: String,
    val name: String,
    val credits: Int = 3,
    val platform: String = "Canvas",
    val description: String = ""
)

enum class EngineeringCategory(val title: String) {
    COMPUTING_AI("Computing & AI"),
    ELECTRONICS_TELECOM("Electronics & Telecom"),
    ELECTRICAL_HARDWARE("Electrical & Hardware"),
    CORE_ENGINEERING("Core Engineering")
}

enum class EngineeringBranch(
    val code: String,
    val shortName: String,
    val fullName: String,
    val category: EngineeringCategory,
    val highlightColorHex: Long,
    val suggestedPlatforms: List<String>,
    val courses: List<CoursePreset>
) {
    CSE_CORE(
        code = "CSE",
        shortName = "CSE",
        fullName = "Computer Science & Engineering",
        category = EngineeringCategory.COMPUTING_AI,
        highlightColorHex = 0xFF2563EB,
        suggestedPlatforms = listOf("Gradescope", "GitHub", "PrairieLearn", "Canvas"),
        courses = listOf(
            CoursePreset("CS 225", "Data Structures & Algorithms", 4, "Gradescope", "Binary trees, graphs, AVL trees, heaps"),
            CoursePreset("CS 374", "Algorithms & Models of Computation", 4, "Gradescope", "Automata, dynamic programming, NP-completeness"),
            CoursePreset("CS 241", "System Programming & Unix", 4, "GitHub", "POSIX threads, memory management, sockets, C"),
            CoursePreset("CS 421", "Programming Languages & Compilers", 3, "PrairieLearn", "Grammars, ASTs, functional programming"),
            CoursePreset("CS 411", "Database Systems", 3, "Canvas", "SQL, indexing, transactions, NoSQL"),
            CoursePreset("CS 425", "Distributed Systems & Cloud", 4, "GitHub", "Consensus algorithms, Raft, Paxos, RPCs"),
            CoursePreset("CS 438", "Communication Networks", 3, "Canvas", "TCP/IP, routing, socket protocols"),
            CoursePreset("MATH 213", "Discrete Mathematics", 3, "Canvas", "Combinatorics, graph proofs, relations")
        )
    ),

    CSE_AIML(
        code = "CSE_AIML",
        shortName = "CSE (AI & ML)",
        fullName = "Computer Science (Artificial Intelligence & Machine Learning)",
        category = EngineeringCategory.COMPUTING_AI,
        highlightColorHex = 0xFF7C3AED,
        suggestedPlatforms = listOf("GitHub", "Kaggle", "Gradescope", "Canvas"),
        courses = listOf(
            CoursePreset("CS 440", "Artificial Intelligence", 3, "Gradescope", "Search heuristics, minimax, probabilistic reasoning"),
            CoursePreset("CS 446", "Machine Learning", 4, "GitHub", "Supervised learning, SVMs, gradient descent, loss formulation"),
            CoursePreset("CS 444", "Deep Learning & Neural Networks", 3, "GitHub", "CNNs, transformers, diffusion, backprop"),
            CoursePreset("CS 447", "Natural Language Processing (NLP)", 3, "Kaggle", "Tokenizers, LLMs, embeddings, attention mechanisms"),
            CoursePreset("STAT 400", "Statistics & Probability for AI", 4, "Canvas", "Bayesian inference, continuous distributions, estimation"),
            CoursePreset("MATH 415", "Applied Linear Algebra", 3, "Canvas", "Eigenvalues, SVD, matrix factorizations"),
            CoursePreset("CS 498", "Reinforcement Learning & LLMs", 3, "GitHub", "Q-learning, policy gradients, RLHF"),
            CoursePreset("CS 225", "Data Structures for AI", 4, "Gradescope", "Vector indices, KD-trees, graph traversals")
        )
    ),

    CSE_DATA_SCIENCE(
        code = "CSE_DS",
        shortName = "CSE (Data Science)",
        fullName = "Computer Science & Data Science / Analytics",
        category = EngineeringCategory.COMPUTING_AI,
        highlightColorHex = 0xFF0D9488,
        suggestedPlatforms = listOf("Kaggle", "GitHub", "Canvas", "Gradescope"),
        courses = listOf(
            CoursePreset("STAT 400", "Statistical Computing & Inference", 4, "Canvas", "Hypothesis testing, Monte Carlo, regression"),
            CoursePreset("CS 411", "Database Systems & Big Data", 3, "Canvas", "Relational algebra, query optimization, Spark"),
            CoursePreset("CS 412", "Introduction to Data Mining", 3, "Gradescope", "Clustering, association rules, outlier analysis"),
            CoursePreset("IS 445", "Data Visualization & Dashboards", 3, "GitHub", "D3, interactive plots, visual analytics"),
            CoursePreset("STAT 432", "Applied Statistical Machine Learning", 3, "Kaggle", "Classification, regularized regression, ensemble methods"),
            CoursePreset("CS 441", "Distributed Big Data Analytics", 4, "GitHub", "Hadoop, PySpark, streaming analytics")
        )
    ),

    ECE(
        code = "ECE",
        shortName = "ECE / ETC",
        fullName = "Electronics & Communication / Telecommunication Engineering",
        category = EngineeringCategory.ELECTRONICS_TELECOM,
        highlightColorHex = 0xFFEA580C,
        suggestedPlatforms = listOf("Canvas", "Gradescope", "PrairieLearn", "GitHub"),
        courses = listOf(
            CoursePreset("ECE 210", "Analog Signal Processing", 4, "Gradescope", "Fourier/Laplace transforms, passive/active filters"),
            CoursePreset("ECE 385", "Digital Systems Laboratory (FPGA)", 3, "GitHub", "SystemVerilog, FPGA timing, memory interfaces"),
            CoursePreset("ECE 313", "Probability in Engineering", 3, "PrairieLearn", "Random variables, Poisson processes, noise modeling"),
            CoursePreset("ECE 329", "Fields and Waves (Electromagnetics)", 3, "Canvas", "Maxwell equations, transmission lines, antennas"),
            CoursePreset("ECE 342", "Electronic Circuits & VLSI", 3, "Canvas", "MOSFET amplifiers, CMOS layout, biasing"),
            CoursePreset("ECE 445", "Senior Engineering Design Lab", 4, "Canvas", "PCB fabrication, microcontroller integration, testing"),
            CoursePreset("ECE 310", "Digital Signal Processing (DSP)", 3, "Gradescope", "Z-transforms, FFT, digital filter design"),
            CoursePreset("ECE 463", "Digital Communications & Telephony", 3, "Canvas", "Modulation (QAM/PSK), channel coding, 5G")
        )
    ),

    EEE(
        code = "EEE",
        shortName = "EEE",
        fullName = "Electrical & Electronics Engineering",
        category = EngineeringCategory.ELECTRICAL_HARDWARE,
        highlightColorHex = 0xFFD97706,
        suggestedPlatforms = listOf("Canvas", "PrairieLearn", "Gradescope"),
        courses = listOf(
            CoursePreset("EEE 205", "Electric Circuit Analysis", 3, "PrairieLearn", "Kirchhoff laws, RLC transients, AC steady state"),
            CoursePreset("EEE 330", "Power Systems Engineering", 3, "Canvas", "Power flow, transformers, grid stability"),
            CoursePreset("EEE 412", "Control Systems & Feedback", 4, "Gradescope", "Bode plots, PID controllers, state space"),
            CoursePreset("EEE 360", "Electromagnetic Fields & Wave Theory", 3, "Canvas", "Dielectrics, magnetostatics, wave guides"),
            CoursePreset("EEE 431", "Electric Machinery & Motors", 3, "Canvas", "Induction machines, synchronous generators"),
            CoursePreset("EEE 476", "Power Electronics & Converters", 3, "Gradescope", "Buck/Boost converters, inverters, IGBTs"),
            CoursePreset("MATH 285", "Differential Equations", 3, "PrairieLearn", "Linear ODEs, boundary value problems")
        )
    ),

    IT(
        code = "IT",
        shortName = "IT & CyberSec",
        fullName = "Information Technology & Cybersecurity",
        category = EngineeringCategory.COMPUTING_AI,
        highlightColorHex = 0xFF0284C7,
        suggestedPlatforms = listOf("GitHub", "Canvas", "Gradescope"),
        courses = listOf(
            CoursePreset("IT 301", "Computer Networks & Architecture", 3, "Canvas", "OSI model, routing protocols, subnetting"),
            CoursePreset("IT 350", "Information Security & Cryptography", 3, "Canvas", "AES, RSA, PKI, authentication"),
            CoursePreset("IT 420", "Cloud Infrastructure & DevOps", 4, "GitHub", "Docker, Kubernetes, CI/CD, AWS architecture"),
            CoursePreset("IT 460", "Penetration Testing & Security Audit", 3, "GitHub", "Network reconnaissance, vulnerabilities, remediation"),
            CoursePreset("IT 210", "Web Systems & Full-Stack Apps", 3, "GitHub", "REST APIs, reactive frontends, auth flow"),
            CoursePreset("IT 330", "Database Administration & Security", 3, "Canvas", "RBAC, database hardening, backup strategies")
        )
    ),

    MECH(
        code = "MECH",
        shortName = "Mechanical",
        fullName = "Mechanical Engineering",
        category = EngineeringCategory.CORE_ENGINEERING,
        highlightColorHex = 0xFFDC2626,
        suggestedPlatforms = listOf("Canvas", "Gradescope", "PrairieLearn"),
        courses = listOf(
            CoursePreset("ME 300", "Thermodynamics", 3, "Gradescope", "Rankine cycle, entropy, refrigeration cycles"),
            CoursePreset("ME 310", "Fluid Mechanics", 4, "Gradescope", "Navier-Stokes, Bernoulli, boundary layer theory"),
            CoursePreset("ME 370", "Mechanical Design & CAD", 3, "Canvas", "Stress analysis, fatigue, gear trains, SolidWorks"),
            CoursePreset("TAM 212", "Engineering Dynamics", 3, "PrairieLearn", "Kinematics, particle kinetics, rigid body rotation"),
            CoursePreset("TAM 251", "Solid Mechanics", 3, "PrairieLearn", "Torsion, beam bending, Mohr's circle"),
            CoursePreset("ME 320", "Heat & Mass Transfer", 3, "Gradescope", "Conduction, convection, radiation, heat exchangers"),
            CoursePreset("ME 340", "Dynamic Systems & Mechanical Controls", 3, "Canvas", "Vibrations, damping, frequency response")
        )
    ),

    CIVIL(
        code = "CIVIL",
        shortName = "Civil & Struct",
        fullName = "Civil & Structural Engineering",
        category = EngineeringCategory.CORE_ENGINEERING,
        highlightColorHex = 0xFF4F46E5,
        suggestedPlatforms = listOf("Canvas", "Gradescope"),
        courses = listOf(
            CoursePreset("CEE 300", "Behavior of Engineering Materials", 3, "Canvas", "Concrete mix design, steel tensile testing"),
            CoursePreset("CEE 310", "Transportation Engineering", 3, "Canvas", "Traffic flow theory, highway geometry"),
            CoursePreset("CEE 360", "Structural Analysis & Trusses", 4, "Gradescope", "Moment distribution, determinate/indeterminate frames"),
            CoursePreset("CEE 330", "Environmental Engineering Science", 3, "Canvas", "Water purification, wastewater treatment, air quality"),
            CoursePreset("CEE 380", "Geotechnical Engineering & Soil Mechanics", 3, "Gradescope", "Shear strength, slope stability, compaction"),
            CoursePreset("CEE 461", "Reinforced Concrete Design", 3, "Gradescope", "Beam shear/flexure design, column axial loads")
        )
    );

    companion object {
        fun fromCode(code: String?): EngineeringBranch {
            if (code == null) return CSE_CORE
            val clean = code.trim().uppercase()
            return entries.firstOrNull { 
                it.code.equals(clean, ignoreCase = true) || 
                it.name.equals(clean, ignoreCase = true) ||
                it.shortName.equals(code, ignoreCase = true) ||
                it.fullName.contains(code, ignoreCase = true)
            } ?: if (clean.contains("AI") || clean.contains("ML") || clean.contains("INTELLIGENCE")) {
                CSE_AIML
            } else if (clean.contains("DATA") || clean.contains("DS") || clean.contains("ANALYTICS")) {
                CSE_DATA_SCIENCE
            } else if (clean.contains("ECE") || clean.contains("ETC") || clean.contains("COMMUNICATION") || clean.contains("TELECOM")) {
                ECE
            } else if (clean.contains("EEE") || clean.contains("ELECTRICAL")) {
                EEE
            } else if (clean.contains("IT") || clean.contains("CYBER") || clean.contains("SECURITY")) {
                IT
            } else if (clean.contains("MECH") || clean.contains("MECHANICAL")) {
                MECH
            } else if (clean.contains("CIVIL") || clean.contains("STRUCT") || clean.contains("ENVIRONMENTAL")) {
                CIVIL
            } else {
                CSE_CORE
            }
        }
    }
}
