package org.maya.forms.data

expect fun generatePdf(
    user: UserProfile,
    course: CfCourse,
    selectedReq: Int,
    req3Text: String,
    modules: List<ModuleEntry>,
    attachedDocs: Set<Int>,
    attachedStudies: List<Pair<String, String>>
): String