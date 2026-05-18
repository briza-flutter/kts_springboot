package com.briza.common.log

/**
 * 这是一个全局静态日志管理器，负责持有应用启动时注入的工厂实现。
 */
object LogManager {
    @Volatile // 同理，这也需要可见性，因为有可能是另一个线程在执行 afterPropertiesSet
    private var factory: AppLoggerFactory? = null

    fun setFactory(factory: AppLoggerFactory) {
        this.factory = factory
    }

    // 内部获取底层真实 Logger 的方法，如果 factory 没就绪则返回 null
    fun getLoggerOrNull(clazz: Class<*>): AppLogger? {
        return factory?.getLogger(clazz)
    }

    fun getLogger(clazz: Class<*>): AppLogger {
        return factory?.getLogger(clazz) ?: NoOpLogger
    }
}

/**
 * 默认兜底实现，防止在 Spring 还没启动完成时（如在某些静态块中）调用日志报错
 */
object NoOpLogger : AppLogger {
    override fun trace(msg: String) {}
    override fun debug(msg: String) {}
    override fun info(msg: String) { println("NO-OP INFO: $msg") }
    override fun warn(msg: String) {}
    override fun error(msg: String) { System.err.println("NO-OP ERROR: $msg") }
    override fun error(msg: String, t: Throwable) {
        System.err.println("NO-OP ERROR: $msg")
        t.printStackTrace()
    }
}

/**
 * 延迟初始化的日志代理类。
 * 解决问题：当 Spring 容器还没完全初始化时（此时 LogManager.factory 还是 null），
 * 部分 Bean 在构造函数中提前调用了 `logger()`。代理类会先返回兜底，直到 factory 就绪后动态替换为真实日志！
 */
class LazyProxyAppLogger(private val clazz: Class<*>) : AppLogger {
    @Volatile
    private var delegate: AppLogger? = null

    private fun getDelegate(): AppLogger {
        var d = delegate
        if (d == null) {
            d = LogManager.getLoggerOrNull(clazz)
            if (d != null) {
                delegate = d // 一旦 factory 加载完毕接管到了，就永久缓存真实的 slf4j logger
                return d
            }
            return NoOpLogger // 如果依然没启动好，临时返回 no-op
        }
        return d
    }

    override fun trace(msg: String) = getDelegate().trace(msg)
    override fun debug(msg: String) = getDelegate().debug(msg)
    override fun info(msg: String) = getDelegate().info(msg)
    override fun warn(msg: String) = getDelegate().warn(msg)
    override fun error(msg: String) = getDelegate().error(msg)
    override fun error(msg: String, t: Throwable) = getDelegate().error(msg, t)
}

/**
 * 【核心】为所有类（包括不在 Spring 管理下的领域实体、值对象）无缝获取 logger！
 * 1. 它是定义在 common (基建防腐层) 的扩展方法。
 * 2. 任何类内直接调用 `logger()`，不需要写类名，泛型 T 自动推导当前类。
 * 3. 它返回的是防腐接口 AppLogger，完全感知不到 SLF4J 的存在。
 */
inline fun <reified T> T.logger(): AppLogger {
    return LazyProxyAppLogger(T::class.java)
}
