import json
import os
from datetime import datetime
from kivy.app import App
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.label import Label
from kivy.uix.textinput import TextInput
from kivy.uix.button import Button
from kivy.uix.scrollview import ScrollView

FAYL = "ayna_yat.json"

bilim_bas = {
    "salam": "Salam Babamyrat! Ahyry ýadyňa düşdümi? Men bolsa ýatdan çykarypsyň öýdüp otyrdym... 😏",
    "aýnam": "How janym, diňleýärin! Ýene näme buýruk bar?",
    "aşykym": "How janym! ❤️",
    "nähili": "Gowy-la, seniň täze buýruklaryňa garaşyp otyryn. Özüň nähili?",
    "görogly": "Bilýän! Saňa «Görogly» dessany diňe aýdym-sazsyz görnüşde gerek!",
    "kitap": "Seniň halaýanyň fantastika dälmi? «Harri Potter», «Başsyz atly» ýa-da «Müň bir gije»!",
    "ferma": "Uly jaýa 14-lik armatur ýeter, giň mihmanhana hökman 18x14 armatur goý!",
    "haý maýmyn": "Haa, ýene başladyňmy?! Beýdip gygyryp dursaň, öýkeläp jogap bermän oturaryn! 😤"
}

class AynaApp(App):
    def build(self):
        if os.path.exists(FAYL):
            with open(FAYL, "r", encoding="utf-8") as f:
                self.bilim = json.load(f)
        else:
            self.bilim = bilim_bas.copy()

        self.owrenyan_sorag = None
        self.kim_soraldy = False

        layout = BoxLayout(orientation="vertical", padding=15, spacing=10)
        self.scroll = ScrollView()
        self.tarih = Label(text="Aýna: Ilki bilen aýt bakaly, sen kim?\n", size_hint_y=None, halign="left", valign="top", font_size="18sp")
        self.tarih.bind(texture_size=self.tarih.setter("size"))
        self.tarih.bind(width=lambda *x: setattr(self.tarih, "text_size", (self.tarih.width, None)))
        self.scroll.add_widget(self.tarih)

        self.giris = TextInput(hint_text="Şu ýere ýaz...", size_hint_y=None, height=110, multiline=False, font_size="18sp")
        btn = Button(text="Iber", size_hint_y=None, height=110, font_size="18sp", background_color=(0.1, 0.6, 0.8, 1))
        btn.bind(on_press=self.jogap_ber)

        layout.add_widget(self.scroll)
        layout.add_widget(self.giris)
        layout.add_widget(btn)
        return layout

    def jogap_ber(self, instance):
        soz = self.giris.text.strip()
        if not soz:
            return
        self.giris.text = ""
        self.tarih.text += f"\nSen: {soz}\n"

        if not self.kim_soraldy:
            self.kim_soraldy = True
            if "babamyrat" in soz.lower():
                self.tarih.text += "Aýna: Haa, özüňsiňmi Babamyrat! Hoş geldiň, ähli bellikleriň ýadymda.\n"
            else:
                self.tarih.text += f"Aýna: Salam {soz}! Men Babamyradyň şahsy kömekçisi Aýna.\n"
            return

        if self.owrenyan_sorag:
            self.bilim[self.owrenyan_sorag] = soz
            with open(FAYL, "w", encoding="utf-8") as f:
                json.dump(self.bilim, f, ensure_ascii=False)
            self.tarih.text += "Aýna: Bolýar, muny hemişelik ýadyma ýazdym! Indi asla unutmaryn.\n"
            self.owrenyan_sorag = None
            return

        arassa = soz.lower().strip(" .,!?")
        if arassa in self.bilim:
            self.tarih.text += f"Aýna: {self.bilim[arassa]}\n"
        else:
            self.owrenyan_sorag = arassa
            self.tarih.text += "Aýna: Muny entek bilemok-da... Näme diýip jogap bereýin? Ýaz, ýatda saklaýyn!\n"

if __name__ == "__main__":
    AynaApp().run()
