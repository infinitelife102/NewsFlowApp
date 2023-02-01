//
//  ContentViewModel.swift
//  NewsFlowApp
//

import Foundation
import shared

extension ContentView{
    @MainActor class ContentViewModel:ObservableObject{
        
        @Published var text = ""
        
        init(){
            Greeting().greeting { response, error in
                self.text = response!
            }
        }
    }
}
