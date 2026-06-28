package dbdumper

import cats.effect.IO
import fs2.Stream
import java.sql.{Connection, DriverManager, ResultSet}

object DbDumper {

  def connect(url: String, user: String, pass: String): IO[Connection] =
    IO(DriverManager.getConnection(url, user, pass))

  def dumpTable(conn: Connection, table: String): Stream[IO, Map[String, String]] =
    Stream.bracket(IO(conn.createStatement()))(
      stmt => {
        val rs = stmt.executeQuery(s"SELECT * FROM $table")
        Stream.eval(IO(rs)).flatMap { rs =>
          Stream.eval(IO(rs.next())).repeat
            .takeWhile(identity)
            .evalMap { _ =>
              IO {
                val meta = rs.getMetaData
                (1 to meta.getColumnCount).map { i =>
                  meta.getColumnName(i) -> rs.getString(i)
                }.toMap
              }
            }
        }
      },
      stmt => IO(stmt.close())
    )

  def exportAll(url: String, user: String, pass: String, tables: List[String]): Stream[IO, String] =
    Stream.bracket(connect(url, user, pass))(
      conn => Stream.emits(tables).flatMap(t => dumpTable(conn, t)).map(_.toString),
      conn => IO(conn.close())
    )

}
