rootProject.name = "UHC"

include("uhc-core")

// scenarios
include("cutclean")
project(":cutclean").projectDir = file("scenarios/cutclean")

include("timebomb")
project(":timebomb").projectDir = file("scenarios/timebomb")

include("flowerpower")
project(":flowerpower").projectDir = file("scenarios/flowerpower")

include("hasteyboys")
project(":hasteyboys").projectDir = file("scenarios/hasteyboys")

include("quickbenches")
project(":quickbenches").projectDir = file("scenarios/quickbenches")

include("maxbenches")
project(":maxbenches").projectDir = file("scenarios/maxbenches")

include("nocrudetools")
project(":nocrudetools").projectDir = file("scenarios/nocrudetools")

include("superheroes")
project(":superheroes").projectDir = file("scenarios/superheroes")

// modes
include("lck-uhc")
project(":lck-uhc").projectDir = file("modes/lck-uhc")

include("lagad-uhc")
project(":lagad-uhc").projectDir = file("modes/lagad-uhc")
