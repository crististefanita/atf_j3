# Subtitrări independente pentru development

`sintel-en.vtt` este copia exactă a subtitrării EN publicate de
[MDN](https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Audio_and_video_delivery/Adding_captions_and_subtitles_to_HTML5_video).
SHA-256: `82da8127b0620ec080d99b99f1954783389482add071a896c3251bb88a42c600`.

© copyright Blender Foundation | durian.blender.org. Sintel este publicat
sub [CC BY 3.0](https://durian.blender.org/sharing/). Fragmentul și exemplul
WebVTT provin din materialul MDN / Ian Devlin; atribuirea se păstrează și
în colecția externă. Fișierul nu este produs de motorul J3.

Manifestul `sintel-smoke.json` fixează bytes video, versiunea sursei, cele
trei ferestre PCM, pragul WER și proveniența. Audio-ul rămâne extern.
Acestea sunt probe development; nu înlocuiesc holdout-ul orb și nu certifică
microfonul fizic. Timpii fragmentului diferă de cei ai filmului YouTube.

`CaptionTrack` păstrează textul, punctuația și diacriticele. Refuză cue-uri
tăiate, suprapuse sau duplicate, hash-uri greșite, referințe automate ori
traduse și markup ambiguu. Cue-ul demonstrativ `[Test]` nu este dialog.
Cititorul acceptă doar subsetul WebVTT folosit de această colecție; alte
constructe cer un adaptor și probe proprii.

[Ghidul de rulare](../../../../../docs/audio/ATF_Speech_Caption_Corpus.md)
separă verificarea referinței, inferența reală și acceptanța fizică.
