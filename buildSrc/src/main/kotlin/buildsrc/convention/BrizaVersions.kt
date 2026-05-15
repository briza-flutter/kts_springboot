// 约定插件无法直接读取 version catalog,这里冗余声明仅供 dependencyManagement BOM 锁版本使用。
package buildsrc.convention

object BrizaVersions {
    const val SPRING_BOOT = "4.0.6"
}
