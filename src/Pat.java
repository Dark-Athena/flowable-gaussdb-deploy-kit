import java.sql.*;
public class Pat {
  public static void main(String[] a) throws Exception {
    try (Connection c = DriverManager.getConnection(a[0], a[1], a[2])) {
      DatabaseMetaData md = c.getMetaData();
      for (String p : new String[]{"ACT_GE_PROPERTY","act_ge_property","FLW_EV_DATABASECHANGELOGLOCK","flw_ev_databasechangeloglock","ACT_RU_%"}) {
        int n=0; try (ResultSet r = md.getTables(null, null, p, null)) { while (r.next()) n++; }
        System.out.println("pat="+p+" rows="+n);
      }
      try (ResultSet r = md.getTables(null, null, null, null)) { int n=0; while(r.next()) n++; System.out.println("all rows="+n); }
    }
  }
}
