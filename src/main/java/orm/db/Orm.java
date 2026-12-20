package orm.db;

import java.lang.reflect.Field;
import java.util.Map.Entry;

public class Orm {

    private final QueryExecutor executor;
    private static Orm orm;

    private Orm() {
        this.executor = new QueryExecutor();
    }

    public static Orm get() {
        if (orm == null) {
            orm = new Orm();
        }
        return orm;
    }

    public void load() {

        Connector.init();

        try {// gets caller class full path
            StackTraceElement ste = Thread.currentThread().getStackTrace()[2];
            Class<?> callerClass = Class.forName(ste.getClassName());
            String s = callerClass.getName();
            int i = s.lastIndexOf(".");
            if (i > -1)
                s = s.substring(i + 1);
            s = s + ".class";
            Object testPath = callerClass.getResource(s);

            Inspector inspector = Inspector.getInspector();
            inspector.inspect(testPath.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }

        if ("create".equals(Connector.ddlAuto)) {
            create();
        }
    }

    private void create() {
        System.out.println("=== create() entered");
        Inspector inspector = Inspector.getInspector();
        for (EntityInfo info : inspector.getEntityInfos().values()) {
            String sql = "CREATE TABLE IF NOT EXISTS " + info.getTableName() + " (\n";
            for (Entry<String, Field> entry : info.getFields().entrySet()) {
                String columnName = entry.getKey();
                Field field = entry.getValue();
                Class fieldType = field.getType();
                String type = "";
                if (fieldType == String.class) {
                    type = "VARCHAR(255)";
                } else if (fieldType == Integer.class || fieldType == Integer.TYPE) {   // .TYPE for primitives
                    type = "INT";
                } else if (fieldType == Long.class || fieldType == Long.TYPE) {
                    type = "BIGINT";
                } else if (fieldType == Boolean.class || fieldType == Boolean.TYPE) {
                    type = "BOOL";
                } else if (fieldType == Float.TYPE || fieldType == Double.TYPE || fieldType == Float.class || fieldType == Double.class) {
                    type = "FLOAT(53)";
                }
                String line = columnName + " " + type + ",\n";
                sql += line;
            }
            sql = sql.substring(0, sql.length()-2);
            sql += "\n);";

            executor.ddl(sql);

            System.out.println("====== DDL Query: ");
            System.out.println(sql);
        }
    }


}
