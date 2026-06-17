package cn.xuemz.generator.utils;

import cn.hutool.core.util.StrUtil;
import cn.xuemz.generator.bean.ColumnData;
import cn.xuemz.pojo.vo.TableInfoVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 操作数据库生成
 *
 * @author xue_mz
 */
@Component
public class CreateBeanUtil {

    private static final Pattern DB_NAME_PATTERN = Pattern.compile("jdbc:mysql://[^/]+/([^?]+)");

    private final DataSource dataSource;

    private final String databaseName;

    public CreateBeanUtil(DataSource dataSource,
                          @Value("${spring.datasource.url}") String datasourceUrl) {
        this.dataSource = dataSource;
        this.databaseName = extractDatabaseName(datasourceUrl);
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public List<TableInfoVo> listTables(String tablePrefix) throws SQLException {
        String sql = "SELECT TABLE_NAME, TABLE_COMMENT FROM INFORMATION_SCHEMA.Tables WHERE table_schema = ?";
        List<TableInfoVo> tableList = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, databaseName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tableName = rs.getString("TABLE_NAME");
                    if (StrUtil.isNotBlank(tablePrefix) && !tableName.startsWith(tablePrefix)) {
                        continue;
                    }
                    TableInfoVo tableInfoVo = new TableInfoVo();
                    tableInfoVo.setTableName(tableName);
                    tableInfoVo.setTableComment(rs.getString("TABLE_COMMENT"));
                    tableList.add(tableInfoVo);
                }
            }
        }
        return tableList;
    }

    public List<ColumnData> getColumnDatas(String tableName) throws SQLException {
        final String sql = "select column_name, data_type, column_comment, 0, 0, character_maximum_length, "
                + "is_nullable nullable, column_key from information_schema.columns "
                + "where table_name = ? and table_schema = ? ORDER BY ordinal_position";

        final List<ColumnData> columnList = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tableName);
            ps.setString(2, databaseName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    final String name = rs.getString(1);
                    String type = rs.getString(2);
                    final String comment = rs.getString(3);
                    final String precision = rs.getString(4);
                    final String scale = rs.getString(5);
                    final String charmaxLength = rs.getString(6) == null ? "" : rs.getString(6);
                    final String nullable = CommUtil.getNullAble(rs.getString(7));
                    final String columnKey = rs.getString("column_key");
                    type = CommUtil.getType(type, precision, scale);
                    final ColumnData cd = new ColumnData();
                    cd.setColumnName(name);
                    cd.setDataType(type);
                    cd.setColumnType(rs.getString(2));
                    cd.setColumnComment(comment);
                    cd.setPrecision(precision);
                    cd.setScale(scale);
                    cd.setCharmaxLength(charmaxLength);
                    cd.setNullable(nullable);
                    cd.setColumnKey(columnKey);
                    columnList.add(cd);
                }
            }
        }
        return columnList;
    }

    /**
     * 获取bean的属性
     */
    public String getBeanFeilds(String tableName) throws SQLException {
        final List<ColumnData> dataList = getColumnDatas(tableName);
        final StringBuffer str = new StringBuffer();
        for (final ColumnData d : dataList) {
            final String name = CommUtil.formatName(d.getColumnName());
            final String type = d.getDataType();
            final String comment = d.getColumnComment();

            str.append("\r\t").append("/**\r\t * ").append(comment).append("\r\t */");
            if ("PRI".equals(d.getColumnKey())) {
                str.append("\r\t").append("@TableId(value = \"").append(d.getColumnName()).append("\", type = IdType.AUTO)");
            }
            str.append("\r\t").append("private ").append(type).append(" ").append(name).append(";");
            str.append("\r\t");
        }
        return str.toString();
    }

    private static String extractDatabaseName(String datasourceUrl) {
        Matcher matcher = DB_NAME_PATTERN.matcher(datasourceUrl);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("无法从数据源 URL 解析数据库名称: " + datasourceUrl);
    }
}
