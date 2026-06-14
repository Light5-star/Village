package village.xuhh.`fun`.ui.util

/**
 * 将常见 HTML 标签转换为纯文本格式
 * 处理 <br/>, <br>, <p>, <div>, <li>, <b>, <strong>, <i>, <em>, &nbsp; 等
 */
fun formatHtmlContent(html: String): String {
    return html
        // 自闭合标签 → 换行
        .replace(Regex("<br\\s*/?>"), "\n")
        .replace(Regex("<p\\s*/?>"), "\n")
        // 块级元素 → 换行
        .replace(Regex("</p>"), "\n")
        .replace(Regex("</div>"), "\n")
        .replace(Regex("</li>"), "\n")
        .replace(Regex("</h[1-6]>"), "\n")
        .replace(Regex("<h[1-6][^>]*>"), "\n")
        // 列表项 → 带缩进
        .replace(Regex("<li[^>]*>"), "  • ")
        // 移除剩余标签
        .replace(Regex("<[^>]+>"), "")
        // HTML 实体
        .replace("&nbsp;", " ")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        // 清理多余换行
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()
}
