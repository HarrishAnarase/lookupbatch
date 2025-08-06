package com.wipro.batch.dao;

import com.zaxxer.hikari.HikariDataSource;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.jdbc.DataSourceBuilder;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Properties;

import oracle.jdbc.pool.OracleDataSource;

@Slf4j
@Setter
public class CustomDataSource {

    private String oracleWalletUse;
    private String dbUrl;
    private String dbUser;
    private String dbPassword;
    private String tnsAdmin;
    private String oracleNetWalletLocation;
    private String driverClass;

    /**
     * Returns DataSource based on whether Oracle Wallet is enabled or not.
     */
    public DataSource getDataSource() throws Exception {
        log.info("CustomDataSource: getDataSource() called...");

        if ("TRUE".equalsIgnoreCase(oracleWalletUse)) {
            log.info("Oracle Wallet enabled. Creating DataSource from Oracle Wallet...");
            return createDataSourceFromOracleWallet();
        } else {
            log.info("Oracle Wallet NOT enabled. Creating standard DataSource...");
            return DataSourceBuilder.create()
                    .type(HikariDataSource.class)
                    .driverClassName(driverClass)
                    .url(dbUrl)
                    .username(dbUser)
                    .password(dbPassword)
                    .build();
        }
    }

    /**
     * Creates DataSource using Oracle Wallet.
     */
    private DataSource createDataSourceFromOracleWallet() throws BatchApplicationFatalException {
        log.info("CustomDataSource: createDataSourceFromOracleWallet() called...");
        log.info("TNS Admin = {}", tnsAdmin);
        log.info("DB URL = {}", dbUrl);
        log.info("Wallet Location = {}", oracleNetWalletLocation);
        log.info("Driver = {}", driverClass);

        try {
            OracleDataSource oracleDataSource = new OracleDataSource();

            // Set Oracle Wallet properties
            System.setProperty("oracle.net.tns_admin", tnsAdmin);
            Properties props = new Properties();
            props.put("oracle.net.wallet_location",
                    "(SOURCE=(METHOD=FILE)(METHOD_DATA=(DIRECTORY=" + oracleNetWalletLocation + ")))");

            oracleDataSource.setConnectionProperties(props);
            oracleDataSource.setURL(dbUrl);

            return oracleDataSource;

        } catch (SQLException exception) {
            log.error("Error creating Oracle Wallet DataSource", exception);
            throw new BatchApplicationFatalException("Failed to create Oracle Wallet DataSource", exception);
        }
    }
}

