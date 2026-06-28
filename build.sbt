name := "db-dumper"
version := "0.1.0"
scalaVersion := "2.12.20"

libraryDependencies ++= Seq(
  "co.fs2"            %% "fs2-core" % "0.10.7",
  "com.h2database"    %  "h2"       % "1.4.197"
)
