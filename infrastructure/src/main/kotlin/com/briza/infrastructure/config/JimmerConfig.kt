package com.briza.infrastructure.config

import org.babyfish.jimmer.sql.dialect.MySqlDialect
import org.babyfish.jimmer.sql.kt.KSqlClient
import org.babyfish.jimmer.sql.kt.newKSqlClient
import org.babyfish.jimmer.sql.runtime.ConnectionManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.datasource.DataSourceUtils
import org.springframework.transaction.annotation.EnableTransactionManagement
import java.sql.Connection
import java.util.function.Function
import javax.sql.DataSource

/**
 * Jimmer ORM 配置：基于现有 DataSource 构建 KSqlClient，复用 Spring 事务。
 */
@Configuration
@EnableTransactionManagement
class JimmerConfig {

    @Bean
    fun kSqlClient(dataSource: DataSource): KSqlClient = newKSqlClient {
        setDialect(MySqlDialect())
        setDefaultBatchSize(128)
        setDefaultListBatchSize(32)
        setConnectionManager(SpringConnectionManager(dataSource))
    }

    private class SpringConnectionManager(private val dataSource: DataSource) : ConnectionManager {
        override fun <R : Any?> execute(con: Connection?, block: Function<Connection, R>): R {
            if (con != null) {
                return block.apply(con)
            }
            val newCon = DataSourceUtils.getConnection(dataSource)
            return try {
                block.apply(newCon)
            } finally {
                DataSourceUtils.releaseConnection(newCon, dataSource)
            }
        }
    }
}
