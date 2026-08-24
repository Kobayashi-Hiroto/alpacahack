package main

import (
	"fmt"
	"html"
	"log"
	"net/http"
	"strings"
	"sync"
	"text/template"

	"github.com/google/uuid"
)

type Xweet struct {
	Content string
	Likes   uint
}

var xweets = struct {
	sync.RWMutex
	m map[uuid.UUID]Xweet
}{
	m: make(map[uuid.UUID]Xweet),
}

type ViewTemplateValue struct {
	ID      string
	Content string
	Likes   uint
}

func main() {
	mux := http.NewServeMux()

	indexTemplate := template.Must(template.ParseFiles("templates/index.html"))
	mux.HandleFunc("GET /", func(w http.ResponseWriter, r *http.Request) {
		if err := indexTemplate.ExecuteTemplate(w, "index.html", nil); err != nil {
			http.Error(w, err.Error(), http.StatusInternalServerError)
		}
	})

	mux.HandleFunc("POST /xweet", func(w http.ResponseWriter, r *http.Request) {
		if err := r.ParseForm(); err != nil {
			http.Error(w, err.Error(), http.StatusBadRequest)
			return
		}

		id := uuid.New()
		content := r.FormValue("content")

		xweets.Lock()
		defer xweets.Unlock()

		xweets.m[id] = Xweet{
			Content: content,
			Likes:   0,
		}

		http.Redirect(w, r, fmt.Sprintf("/view/%s", id.String()), http.StatusSeeOther)
	})

	mux.HandleFunc("POST /like/{id}", func(w http.ResponseWriter, r *http.Request) {
		id := r.PathValue("id")

		xweetID, err := uuid.Parse(id)
		if err != nil {
			http.Error(w, "invalid UUID", http.StatusBadRequest)
			return
		}

		xweets.Lock()
		defer xweets.Unlock()

		xweet, ok := xweets.m[xweetID]
		if !ok {
			http.Error(w, "Xweet not found", http.StatusNotFound)
			return
		}

		xweet.Likes++
		xweets.m[xweetID] = xweet
		w.WriteHeader(http.StatusOK)
		if _, err := fmt.Fprint(w, xweet.Likes); err != nil {
			log.Printf("write response: %v", err)
		}
	})

	mux.HandleFunc("POST /dislike/{id}", func(w http.ResponseWriter, r *http.Request) {
		id := r.PathValue("id")

		xweetID, err := uuid.Parse(id)
		if err != nil {
			http.Error(w, "invalid UUID", http.StatusBadRequest)
			return
		}

		xweets.Lock()
		defer xweets.Unlock()

		xweet, ok := xweets.m[xweetID]
		if !ok {
			http.Error(w, "Xweet not found", http.StatusNotFound)
			return
		}

		if xweet.Likes > 0 {
			xweet.Likes--
			xweets.m[xweetID] = xweet
		}

		w.WriteHeader(http.StatusOK)
		if _, err := fmt.Fprint(w, xweet.Likes); err != nil {
			log.Printf("write response: %v", err)
		}
	})

	viewTemplate := template.Must(template.ParseFiles("templates/view.html"))
	mux.HandleFunc("GET /view/{id}", func(w http.ResponseWriter, r *http.Request) {
		id := r.PathValue("id")
		uuid, err := uuid.Parse(id)
		if err != nil {
			http.Error(w, err.Error(), http.StatusBadRequest)
			return
		}

		xweets.RLock()
		defer xweets.RUnlock()

		xweet, ok := xweets.m[uuid]
		if !ok {
			http.Error(w, "Xweet not found", http.StatusNotFound)
			return
		}

		content := html.EscapeString(xweet.Content)
		content = strings.ReplaceAll(content, "\n", " ")
		content = strings.ReplaceAll(content, "\r", " ")

		value := ViewTemplateValue{
			ID:      id,
			Content: content,
			Likes:   xweet.Likes,
		}

		if err := viewTemplate.ExecuteTemplate(w, "view.html", value); err != nil {
			http.Error(w, err.Error(), http.StatusInternalServerError)
		}

	})

	log.Println("listening on :3000")
	log.Fatal(http.ListenAndServe(":3000", mux))
}
