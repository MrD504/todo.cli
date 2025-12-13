(ns todo.input
  (:require [clojure.string :as str]
            [lanterna.screen :as s]))

(defn clear-line [scr width]
  (s/put-string scr 0 0 (apply str (repeat width " "))))

(defn delete-char [chars pos]
  (if (pos? pos)
    (vec (concat  (subvec chars 0 (dec pos))
                  (subvec chars pos)))
    chars))

(defn insert-char [chars pos c]
  (vec (concat (subvec chars 0 pos)
               [c] (subvec chars pos))))

(defn read-str [scr prompt]
  "Put a prompt on the screen and wait for an input"
  (s/clear scr)
  (loop [chars [] pos 0]
    (let [line-width (+ (count prompt) (count chars) 1)]
      (clear-line scr line-width)
      (s/put-string scr 0 0 (str prompt (apply str chars)) {:fg :default})
      (s/move-cursor scr (+ (count prompt) pos) 0)
      (s/redraw scr))
    (let [key (s/get-key-blocking scr)]
      (cond
        (= key :enter) (apply str chars)
        (= key :left) (recur chars (max 0 (dec pos)))
        (= key :right) (recur chars (min (count chars) (inc pos)))
        (= key :backspace) (recur (delete-char chars pos) (max 0 (dec pos)))
        (char? key) (recur (insert-char chars pos key) (inc pos))
        :else
        (recur chars pos)))))

