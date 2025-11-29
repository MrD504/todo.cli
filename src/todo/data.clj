(ns todo.data)

(def job1 {:job/id (random-uuid)
           :job/title "Learn data modelling"
           :job/status :todo
           :job/created (java.time.Instant/now)})

(def jobs (atom []))

