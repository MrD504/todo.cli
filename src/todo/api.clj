(ns todo.api
  (:require
   [todo.data :as db]
   [clojure.string :as str]))

(defonce column-names ["ID" "Status" "Title"])

(defn convert-jobs-to-rows [jobs]
  (map (fn [job] [(job :job/id) (job :job/status)
                  (job :job/title)]) jobs))

(defn get-largest [a b]
  (if (> a b)
    a
    b))

(defn calculate-column-legths [rows]
  (reduce (fn [acc row]
            (map rows (get-largest acc row))) []))

(defn todo? [job]
  (= (:job/status job) :todo))

(defn done? [job]
  (= (:job/status job) :done))

(defn get-outstanding-jobs [jobs]
  (filter todo? jobs))

(defn get-completed-jobs [jobs]
  (filter done? jobs))

(defn list-jobs []
  @db/jobs)

(defn list-outstanding-jobs []
  (->>
   (list-jobs)
   (get-outstanding-jobs)))

(defn create-job [title]
  {:job/id (random-uuid)
   :job/title title
   :job/status :todo
   :job/created (java.time.Instant/now)})

(defn delete-completed-jobs! []
  (swap! db/jobs #(remove done? %)))

(defn update-job-list! [new-job]
  (swap! db/jobs conj new-job))

(defn change-job-status! []
  (println "TODO"))

(comment
  (get-outstanding-jobs @db/jobs)
  (convert-jobs-to-rows (list-jobs))
  (get-largest 1 3)
  (get-largest 3 1)
  (calculate-column-legths (convert-jobs-to-rows @db/jobs)))
