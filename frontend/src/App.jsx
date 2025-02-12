import {BrowserRouter as Router, Route, Routes} from "react-router-dom";
import Header from "./components/Header";
import Home from "./pages/Home";
import Personal from "./pages/Personal";
import Footer from "./components/Footer";

const App = () => {
    return (
        <Router> {/* Router should wrap everything */}
            <div className="main-content">
                <Header/>
                <Routes>
                    <Route path="/" element={<Home/>}/>
                    <Route path="/personal" element={<Personal/>}/>
                </Routes>
                <Footer/>
            </div>
        </Router>
    );
};

export default App;
